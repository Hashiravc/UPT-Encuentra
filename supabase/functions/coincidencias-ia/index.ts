import { completarEmbeddings, MODELO, DIMENSIONES } from './core.mjs';

const respuesta = (status: number, data: unknown) => Response.json(data, { status });
Deno.serve(async (req: Request) => {
  if (req.method !== 'POST') return respuesta(405, { error: 'Metodo no permitido' });
  const url = Deno.env.get('SUPABASE_URL');
  const admin = Deno.env.get('SUPABASE_SERVICE_ROLE_KEY');
  const clave = Deno.env.get('OPENAI_API_KEY');
  if (!url || !admin || !clave) return respuesta(503, { error: 'IA no configurada' });
  const token = req.headers.get('Authorization');
  if (!token?.startsWith('Bearer ')) return respuesta(401, { error: 'Inicia sesion' });
  try {
    // Verificacion real del usuario: nunca confiar en un id recibido del telefono.
    const auth = await fetch(`${url}/auth/v1/user`, {
      headers: { apikey: admin, Authorization: token }, signal: AbortSignal.timeout(8000),
    });
    if (!auth.ok) return respuesta(401, { error: 'Sesion no valida' });
    const usuario = await auth.json();
    const body = await req.json();
    if (typeof body.perdida_id !== 'string' ||
        !/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(body.perdida_id)) {
      return respuesta(400, { error: 'Reporte no valido' });
    }
    const headers = { apikey: admin, Authorization: `Bearer ${admin}`, 'Content-Type': 'application/json' };
    async function rest(path: string, datos: unknown, prefer?: string) {
      const res = await fetch(`${url}/rest/v1/${path}`, { method: 'POST',
        headers: { ...headers, ...(prefer ? { Prefer: prefer } : {}) }, body: JSON.stringify(datos),
        signal: AbortSignal.timeout(15000) });
      if (!res.ok) {
        const error = await res.json().catch(() => ({}));
        if (error.code === 'P0001') throw new Error('limite');
        if (error.code === 'P0002') throw new Error('reporte');
        throw new Error('persistencia');
      }
      return res.status === 204 || prefer?.includes('return=minimal') ? null : res.json();
    }
    const parametros = { usuario_id: usuario.id, perdida_id: body.perdida_id };
    const documentos = await rest('rpc/preparar_busqueda_ia', parametros);
    await completarEmbeddings(documentos, {
      generar: async (input: string[]) => {
        const res = await fetch('https://api.openai.com/v1/embeddings', { method: 'POST',
          headers: { Authorization: `Bearer ${clave}`, 'Content-Type': 'application/json' },
          body: JSON.stringify({ model: MODELO, dimensions: DIMENSIONES, input, encoding_format: 'float' }),
          signal: AbortSignal.timeout(25000) });
        if (!res.ok) throw new Error('openai');
        return (await res.json()).data;
      },
      guardar: (filas: unknown[]) => rest('reporte_embeddings?on_conflict=reporte_id', filas,
        'resolution=merge-duplicates,return=minimal'),
    });
    const resultados = await rest('rpc/resolver_busqueda_ia', parametros);
    return respuesta(200, resultados);
  } catch (error) {
    const motivo = error instanceof Error ? error.message : '';
    if (motivo === 'limite') return respuesta(429, { error: 'Espera diez segundos antes de actualizar' });
    if (motivo === 'reporte') return respuesta(404, { error: 'Reporte no disponible' });
    // No devolver errores del proveedor, tokens ni descripciones al cliente/logs.
    return respuesta(503, { error: 'No se pudo completar la busqueda con IA' });
  }
});
