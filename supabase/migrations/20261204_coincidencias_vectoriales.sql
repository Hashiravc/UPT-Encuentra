-- Requiere la migracion de cuentas/recuperacion. No modifica reportes existentes.
begin;
create extension if not exists vector with schema extensions;

create table if not exists public.reporte_embeddings (
 reporte_id uuid primary key references public.reportes(id) on delete cascade,
 modelo text not null check(modelo='text-embedding-3-small'),
 texto_hash text not null,
 embedding extensions.vector(512) not null,
 actualizado_en timestamptz not null default now()
);
alter table public.reporte_embeddings enable row level security;
revoke all on public.reporte_embeddings from public, anon, authenticated;
grant select,insert,update,delete on public.reporte_embeddings to service_role;

-- Solo los campos publicos se envian a OpenAI, nunca particulares, fotos ni autores.
create or replace function privado.texto_embedding(r public.reportes) returns text
language sql immutable set search_path='' as $$
 select concat_ws(' | ',r.descripcion,nullif(r.caracteristicas->>'marca',''),
 nullif(r.caracteristicas->>'modelo',''),nullif(r.caracteristicas->>'color',''));
$$;

create or replace function privado.filtros_ia(p public.reportes,h public.reportes) returns boolean
language sql stable set search_path='' as $$
 select p.tipo='PERDIDO' and p.estado='ACTIVO' and h.tipo='ENCONTRADO'
 and h.estado in('ACTIVO','EN_CUSTODIA') and p.autor_id<>h.autor_id
 and privado.normalizar(p.categoria)=privado.normalizar(h.categoria)
 and h.fecha_evento between p.fecha_evento-1 and p.fecha_evento+30
 and not(privado.normalizar(p.caracteristicas->>'marca')<>'' and privado.normalizar(h.caracteristicas->>'marca')<>''
   and privado.normalizar(p.caracteristicas->>'marca')<>privado.normalizar(h.caracteristicas->>'marca'))
 and not(privado.normalizar(p.caracteristicas->>'modelo')<>'' and privado.normalizar(h.caracteristicas->>'modelo')<>''
   and privado.normalizar(p.caracteristicas->>'modelo')<>privado.normalizar(h.caracteristicas->>'modelo'));
$$;

-- Conserva el motor anterior para reportes aun no indexados y despliegues previos.
do $$ begin
 if to_regprocedure('privado.puntuar_pre_openai(public.reportes,public.reportes,jsonb,jsonb)') is null then
  alter function privado.puntuar(public.reportes,public.reportes,jsonb,jsonb) rename to puntuar_pre_openai;
 end if;
end; $$;
create or replace function privado.puntuar(p public.reportes,h public.reportes,cp jsonb,ch jsonb)
returns integer language plpgsql stable set search_path='' as $$
declare sem double precision;
begin
 if not privado.filtros_ia(p,h) then return null; end if;
 select 1-(ep.embedding operator(extensions.<=>) eh.embedding) into sem
 from public.reporte_embeddings ep cross join public.reporte_embeddings eh
 where ep.reporte_id=p.id and eh.reporte_id=h.id and ep.modelo=eh.modelo
 and ep.texto_hash=md5(privado.texto_embedding(p)) and eh.texto_hash=md5(privado.texto_embedding(h));
 if sem is null then return privado.puntuar_pre_openai(p,h,cp,ch); end if;
 -- Similitud de descripcion: propone una revision, nunca demuestra propiedad.
 if sem<0.78 then return null; end if;
 return least(100,round(85*sem+case when privado.normalizar(p.zona)=privado.normalizar(h.zona) then 5 else 0 end
   +case when abs(h.fecha_evento-p.fecha_evento)<=3 then 10 else 5 end)::integer);
end; $$;

create table if not exists public.busquedas_ia (
 usuario_id uuid primary key references auth.users(id) on delete cascade,
 ultima timestamptz not null
);
alter table public.busquedas_ia enable row level security;
revoke all on public.busquedas_ia from public,anon,authenticated;

-- Invocable exclusivamente por la funcion de servidor despues de validar el JWT.
-- Acota el lote a una perdida y 40 hallazgos. La verificacion presencial sigue vigente.
create or replace function public.preparar_busqueda_ia(usuario_id uuid, perdida_id uuid)
returns table(id uuid,texto text,texto_hash text,embedding extensions.vector(512))
language plpgsql security definer set search_path='' as $$
declare p public.reportes; dp jsonb; admitido uuid;
begin
 select * into strict p from public.reportes r where r.id=perdida_id and r.autor_id=usuario_id
 and r.tipo='PERDIDO' and r.estado='ACTIVO';
 insert into public.busquedas_ia as b values(usuario_id,clock_timestamp())
 on conflict on constraint busquedas_ia_pkey do update set ultima=excluded.ultima
 where b.ultima < clock_timestamp()-interval '10 seconds' returning b.usuario_id into admitido;
 if admitido is null then raise exception 'Espera diez segundos antes de actualizar.' using errcode='P0001'; end if;
 select d.particulares into dp from public.reporte_detalles d where d.reporte_id=p.id;
 return query
 with candidatos as (
  select h.* from public.reportes h join public.reporte_detalles d on d.reporte_id=h.id
  where h.tipo='ENCONTRADO' and h.estado in('ACTIVO','EN_CUSTODIA') and h.autor_id<>usuario_id
   and privado.normalizar(h.categoria)=privado.normalizar(p.categoria)
   and h.fecha_evento between p.fecha_evento-1 and p.fecha_evento+30
   and privado.filtros_ia(p,h)
  order by abs(h.fecha_evento-p.fecha_evento),h.id limit 40
 ), documentos as (select p as reporte union all select r from public.reportes r join candidatos c on c.id=r.id)
 select (d.reporte).id,privado.texto_embedding(d.reporte),md5(privado.texto_embedding(d.reporte)),e.embedding
 from documentos d left join public.reporte_embeddings e on e.reporte_id=(d.reporte).id
  and e.modelo='text-embedding-3-small' and e.texto_hash=md5(privado.texto_embedding(d.reporte));
end; $$;

-- Distancia coseno calculada en PostgreSQL/pgvector; no envia la BD al modelo.
create or replace function public.resolver_busqueda_ia(usuario_id uuid, perdida_id uuid)
returns setof public.coincidencias language plpgsql security definer set search_path='' as $$
declare p public.reportes; dp jsonb; objetivo extensions.vector(512); h record; puntos integer;
begin
 select * into strict p from public.reportes r where r.id=perdida_id and r.autor_id=usuario_id
  and r.tipo='PERDIDO' and r.estado='ACTIVO' for update;
 select d.particulares into dp from public.reporte_detalles d where d.reporte_id=p.id;
 select e.embedding into strict objetivo from public.reporte_embeddings e where e.reporte_id=p.id
  and e.modelo='text-embedding-3-small' and e.texto_hash=md5(privado.texto_embedding(p));
 update public.coincidencias c set activa=false where c.perdida_id=p.id;
 for h in
  select r.*, greatest(0,least(1,1-(e.embedding operator(extensions.<=>) objetivo))) as similitud,
   privado.puntuar(p,r,dp,d.particulares) as reglas
  from public.reportes r join public.reporte_detalles d on d.reporte_id=r.id
   join public.reporte_embeddings e on e.reporte_id=r.id
  where r.tipo='ENCONTRADO' and r.estado in('ACTIVO','EN_CUSTODIA') and r.autor_id<>usuario_id
   and e.modelo='text-embedding-3-small' and e.texto_hash=md5(privado.texto_embedding(r))
   and privado.normalizar(r.categoria)=privado.normalizar(p.categoria)
   and r.fecha_evento between p.fecha_evento-1 and p.fecha_evento+30
   and privado.puntuar(p,r,dp,d.particulares) is not null
  order by privado.puntuar(p,r,dp,d.particulares) desc,r.id
  limit 5
 loop
  puntos:=h.reglas;
  insert into public.coincidencias(perdida_id,hallazgo_id,solicitante_id,categoria,zona,fecha_evento,puntaje,motivos)
  values(p.id,h.id,usuario_id,h.categoria,h.zona,h.fecha_evento,puntos,
   '["Ordenado con IA por similitud semántica","Categoría y datos generales compatibles; propiedad pendiente de verificar","El puntaje no es una probabilidad ni confirma propiedad"]')
  on conflict on constraint coincidencias_perdida_id_hallazgo_id_key do update
   set puntaje=excluded.puntaje,motivos=excluded.motivos,activa=true,actualizado_en=now();
 end loop;
 return query select c.* from public.coincidencias c where c.perdida_id=p.id and c.activa order by c.puntaje desc,c.id;
end; $$;
revoke all on function public.preparar_busqueda_ia(uuid,uuid),public.resolver_busqueda_ia(uuid,uuid) from public,anon,authenticated;
grant execute on function public.preparar_busqueda_ia(uuid,uuid),public.resolver_busqueda_ia(uuid,uuid) to service_role;
commit;
