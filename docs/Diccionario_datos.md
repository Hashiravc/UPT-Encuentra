# Diccionario de datos — UPT Encuentra

**Fuentes:** entidades Room, DTO Retrofit y migración `supabase/migrations/20261112_cuentas_fotos_recuperacion.sql`.
**Convención:** “No nulo” significa que la columna/modelo exige valor; “opcional” permite `null` o valor por defecto. Los límites de tamaño de texto se expresan en caracteres salvo que se indique lo contrario.

## 1. Diagrama entidad-relación remoto

```mermaid
erDiagram
    AUTH_USERS ||--|| PERFILES : tiene
    AUTH_USERS ||--o{ REPORTES : autor
    REPORTES ||--|| REPORTE_DETALLES : complementa
    REPORTES ||--o{ COINCIDENCIAS : perdida_o_hallazgo
    AUTH_USERS ||--o{ COINCIDENCIAS : solicitante
    COINCIDENCIAS ||--o{ SOLICITUDES_RECUPERACION : origina
    AUTH_USERS ||--o{ SOLICITUDES_RECUPERACION : reclama
    REPORTES ||--o| CUSTODIAS : recibe
    SOLICITUDES_RECUPERACION ||--o| ENTREGAS : culmina
    AUTH_USERS ||--o{ ENTREGAS : encargado
    AUTH_USERS ||--o{ ENTREGAS : destinatario

    AUTH_USERS {
        uuid id PK
    }
    PERFILES {
        uuid id PK,FK
        text nombre
        text correo
        text rol
        timestamptz creado_en
    }
    REPORTES {
        uuid id PK
        uuid autor_id FK
        text tipo
        text categoria
        text descripcion
        date fecha_evento
        text zona
        text referencia
        jsonb caracteristicas
        text area_entrega
        text estado
        integer version
        timestamptz creado_en
        timestamptz actualizado_en
    }
    REPORTE_DETALLES {
        uuid reporte_id PK,FK
        uuid autor_id FK
        jsonb particulares
        text foto_ruta
    }
    COINCIDENCIAS {
        uuid id PK
        uuid perdida_id FK
        uuid hallazgo_id FK
        uuid solicitante_id FK
        integer puntaje
        jsonb motivos
        boolean activa
    }
    SOLICITUDES_RECUPERACION {
        uuid id PK
        uuid coincidencia_id FK
        uuid solicitante_id FK
        uuid perdida_id FK
        uuid hallazgo_id FK
        text explicacion
        text estado
    }
    CUSTODIAS {
        uuid reporte_id PK,FK
        text area
        uuid recibido_por FK
        timestamptz recibido_en
    }
    ENTREGAS {
        uuid id PK
        uuid solicitud_id FK
        uuid entregado_por FK
        uuid entregado_a FK
        timestamptz entregado_en
    }
```

> La migración documentada no crea inicialmente `public.reportes`; asume que ya existe. Los campos indicados para esa tabla se deducen de las funciones, restricciones y consultas de la migración. Deben contrastarse con el esquema efectivo del proyecto Supabase antes de operar sobre otra instancia.

## 2. Modelo remoto

### 2.1 `public.perfiles`

| Campo | Tipo PostgreSQL | Nulo | Restricciones / significado |
|---|---|---:|---|
| `id` | `uuid` | No | PK y FK a `auth.users(id)`. Identidad del usuario. |
| `nombre` | `text` | No | 1–100 caracteres; nombre de presentación. |
| `correo` | `text` | No | Correo asociado a la cuenta. |
| `rol` | `text` | No | `usuario` por defecto o `encargado`; el registro normal no concede encargado. |
| `creado_en` | `timestamptz` | No | `now()` por defecto. |

Un trigger crea el perfil al insertar usuario en Auth; el backfill de migración crea perfiles faltantes con nombre derivado de metadatos/correo.

### 2.2 `public.reportes`

| Campo | Tipo observado | Nulo | Restricciones / significado |
|---|---|---:|---|
| `id` | `uuid` | No | Identificador del reporte. PK asumida por las referencias y funciones. |
| `autor_id` | `uuid` | No | Identidad del propietario del reporte; se compara con `auth.uid()`. |
| `tipo` | texto | No | `PERDIDO` o `ENCONTRADO`, según contrato de app. |
| `categoria` | texto | No | Categoría funcional del objeto. |
| `descripcion` | texto | No | Descripción visible del reporte. |
| `fecha_evento` | `date` | No | Fecha del evento; no puede ser futura según trigger. |
| `zona` | texto | No | Zona reportada en campus. |
| `referencia` | texto | No | Referencia descriptiva de ubicación. |
| `caracteristicas` | `jsonb` | No | Objeto JSON con `marca`, `modelo` y `color`. |
| `area_entrega` | texto | Sí | Área donde se deja un hallazgo; la app la requiere para `ENCONTRADO`. |
| `estado` | texto | No | Uno de `ACTIVO`, `CANCELADO`, `EN_CUSTODIA`, `RECUPERADO`. |
| `version` | `integer` | No | Mayor que 0; aumenta al realizar transición de estado. |
| `creado_en` | `timestamptz` | No | Fecha de creación usada para ordenar listas. |
| `actualizado_en` | `timestamptz` | No | El trigger `validar_reporte` lo actualiza. |

**Contrato JSON de `caracteristicas`:**

| Clave | Tipo | Límite cliente |
|---|---|---:|
| `marca` | string | 80 caracteres |
| `modelo` | string | 80 caracteres |
| `color` | string | 80 caracteres |

`marca`, `modelo` y `color` son opcionales en formulario y se serializan dentro de `caracteristicas`. El `CREATE TABLE` base y límites exactos originales de la tabla no están en la migración aquí documentada.

### 2.3 `public.reporte_detalles`

| Campo | Tipo PostgreSQL | Nulo | Restricciones / significado |
|---|---|---:|---|
| `reporte_id` | `uuid` | No | PK/FK a `public.reportes(id)`. |
| `autor_id` | `uuid` | No | FK a `auth.users(id)`; base de la política de lectura autorizada. |
| `particulares` | `jsonb` | No | Objeto privado con `senal`, `accesorios`, `inscripcion`; default con cadenas vacías. Texto JSON de hasta 2048 bytes. |
| `foto_ruta` | `text` | Sí | Ruta dentro del bucket privado; para subida debe seguir `{autor UUID}/{reporte UUID}/{SHA-256}.jpg`. |

Cada atributo particular debe ser string de hasta 160 caracteres. La validación de app exige al menos uno no vacío para publicar un reporte.

### 2.4 `public.coincidencias`

| Campo | Tipo PostgreSQL | Nulo | Restricciones / significado |
|---|---|---:|---|
| `id` | `uuid` | No | PK; default `gen_random_uuid()`. |
| `perdida_id` | `uuid` | No | FK al reporte perdido. |
| `hallazgo_id` | `uuid` | No | FK al reporte encontrado candidato. |
| `solicitante_id` | `uuid` | No | FK a usuario que inició búsqueda; select limitado por RLS. |
| `categoria` | `text` | No | Resumen público del candidato. |
| `zona` | `text` | No | Resumen público del candidato. |
| `fecha_evento` | `date` | No | Fecha resumida del hallazgo. |
| `puntaje` | `integer` | No | Restricción 0–100; orden de afinidad, no probabilidad de propiedad. |
| `motivos` | `jsonb` | No | Motivos generales, sin revelar textos particulares. |
| `activa` | `boolean` | No | Default `true`; se desactiva al recalcular o cerrar reportes. |
| `actualizado_en` | `timestamptz` | No | Default `now()`. |

Restricción única `(perdida_id, hallazgo_id)`. La lectura se limita a `solicitante_id = auth.uid()`.

### 2.5 `public.solicitudes_recuperacion`

| Campo | Tipo PostgreSQL | Nulo | Restricciones / significado |
|---|---|---:|---|
| `id` | `uuid` | No | PK enviado por cliente, estable para idempotencia. |
| `coincidencia_id` | `uuid` | No | FK a coincidencia autorizada y activa. |
| `solicitante_id` | `uuid` | No | FK a cuenta reclamante. |
| `perdida_id` | `uuid` | No | FK a la pérdida propia. |
| `hallazgo_id` | `uuid` | No | FK al hallazgo candidato. |
| `explicacion` | `text` | No | 10–1000 caracteres tras `btrim`. Información privada. |
| `estado` | `text` | No | `PENDIENTE`, `APROBADA`, `RECHAZADA` o `ENTREGADA`; default `PENDIENTE`. |
| `creado_en` | `timestamptz` | No | Default `now()`. |
| `actualizado_en` | `timestamptz` | No | Default `now()`; actualizado al resolver. |

Índices parciales: no más de una solicitud pendiente/aprobada por solicitante y hallazgo; no más de una solicitud aprobada por hallazgo. La lectura se limita al solicitante o a encargado.

### 2.6 `public.custodias`

| Campo | Tipo PostgreSQL | Nulo | Restricciones / significado |
|---|---|---:|---|
| `reporte_id` | `uuid` | No | PK/FK al hallazgo recibido. |
| `area` | `text` | No | Área de recepción, entre 1 y 120 caracteres no blancos. |
| `recibido_por` | `uuid` | No | FK a usuario encargado. |
| `recibido_en` | `timestamptz` | No | Default `now()`. |

### 2.7 `public.entregas`

| Campo | Tipo PostgreSQL | Nulo | Restricciones / significado |
|---|---|---:|---|
| `id` | `uuid` | No | PK con `gen_random_uuid()` por defecto. |
| `solicitud_id` | `uuid` | No | FK único a solicitud resuelta como entregada. |
| `entregado_por` | `uuid` | No | FK a encargado que registra la entrega. |
| `entregado_a` | `uuid` | No | FK a reclamante que recibe el objeto. |
| `entregado_en` | `timestamptz` | No | Default `now()`. |

La política permite lectura al destinatario o encargado.

### 2.8 Supabase Storage — bucket `fotos-reportes`

No es tabla de negocio; los objetos se guardan en `storage.objects`.

| Propiedad | Valor |
|---|---|
| ID/nombre | `fotos-reportes` |
| Público | `false` |
| MIME permitido | `image/jpeg` |
| Tamaño máximo configurado | 5 MiB (5,242,880 bytes) |
| Ruta | `{autor_uuid}/{reporte_uuid}/{sha256_hex}.jpg` |
| Escritura | Usuario autenticado; primer segmento de ruta igual a `auth.uid()`. |
| Lectura | Propietario o cuenta encargada, según política de migración. |

## 3. Modelo local Room

Base local `upt_encuentra.db`, versión 3, con migraciones explícitas 1→2 y 2→3. Los nombres de tabla/columna son sensibles a la definición de Room.

### 3.1 Tabla `reportes`

| Columna Room | Tipo Kotlin/SQLite | Nulo | Significado |
|---|---|---:|---|
| `id` | `String` / `TEXT` | No | PK del reporte; también ID remoto. |
| `tipo` | `String` | No | Tipo de reporte serializado. |
| `categoria` | `String` | No | Categoría. |
| `descripcion` | `String` | No | Descripción. |
| `fechaEvento` | `String` | No | Fecha ISO-8601 local. |
| `zona` | `String` | No | Zona. |
| `referencia` | `String` | No | Referencia en campus. |
| `marca` | `String` | No | Atributo general marca. |
| `modelo` | `String` | No | Atributo general modelo. |
| `color` | `String` | No | Atributo general color. |
| `areaEntrega` | `String?` | Sí | Área de entrega de hallazgo. |
| `estado` | `String` | No | Estado. |
| `version` | `Int` | No | Versión local/remota. |
| `creadoEn` | `Long` | No | Epoch millis usado en orden local. |
| `cuentaId` | `String` | No | ID de cuenta propietaria; default `''` en datos legados/demostración. |
| `senal` | `String` | No | Característica particular, default `''`. |
| `accesorios` | `String` | No | Característica particular, default `''`. |
| `inscripcion` | `String` | No | Característica particular, default `''`. |
| `fotoLocal` | `String?` | Sí | Ruta de archivo privado local. |
| `fotoRemota` | `String?` | Sí | Ruta de objeto remoto privado. |

Las consultas habituales observan por `cuentaId`. Los registros sin cuenta se emplean en modo demostración hasta que la persona confirma importarlos.

### 3.2 Tabla `pendientes`

| Columna | Tipo Kotlin/SQLite | Nulo | Significado |
|---|---|---:|---|
| `reporteId` | `String` | No | PK y FK a `reportes.id`, borrado en cascada. |
| `version` | `Int` | No | Versión a confirmar al sincronizar. |
| `payloadJson` | `String` | No | Instantánea serializada `ReporteDto` pendiente. |
| `creadoEn` | `Long` | No | Epoch millis de encolado. |
| `cuentaId` | `String` | No | Cuenta a la que corresponde; default `''` en datos legados. |

La DAO elimina una pendiente solo si coinciden ID, versión y cuenta.

### 3.3 Tabla `coincidencias`

| Columna | Tipo Kotlin/SQLite | Nulo | Significado |
|---|---|---:|---|
| `id` | `String` | No | PK local; remoto UUID o combinación local en modo demostración. |
| `perdidaId` | `String` | No | ID de pérdida propia. |
| `categoria` | `String` | No | Resumen del candidato. |
| `zona` | `String` | No | Zona resumida. |
| `fecha` | `String` | No | Fecha ISO. |
| `puntaje` | `Int` | No | Puntaje (0–100 según contrato remoto). |
| `motivosJson` | `String` | No | Lista de motivos serializada JSON. |
| `cuentaId` | `String` | No | Cuenta/espacio local dueño del resultado. |

### 3.4 Tabla `solicitudes`

| Columna | Tipo Kotlin/SQLite | Nulo | Significado |
|---|---|---:|---|
| `id` | `String` | No | PK local/UUID remoto. |
| `coincidenciaId` | `String` | No | Coincidencia elegida. |
| `perdidaId` | `String` | No | Pérdida de la solicitud. |
| `hallazgoId` | `String` | No | Hallazgo candidato; en la respuesta online lo asigna el servidor. |
| `explicacion` | `String` | No | Texto privado del reclamante. |
| `estado` | `String` | No | Estado remoto o local (`PENDIENTE_LOCAL`, `PENDIENTE_ENVIO`, etc.). |
| `cuentaId` | `String` | No | Cuenta solicitante. |

Los valores de estado local de cola no deben confundirse con el enum remoto: `PENDIENTE_ENVIO` indica trabajo aún no enviado, mientras el servidor usa `PENDIENTE` para el reclamo creado.

## 4. DTO y contrato de intercambio

### `ReporteDto`

Campos: `id`, `tipo`, `categoria`, `descripcion`, `fechaEvento`, `zona`, `referencia`, `caracteristicas { marca, modelo, color }`, `areaEntrega?`, `estado`, `version`, `particulares? { senal, accesorios, inscripcion }`, `fotoLocal?` (solo local) y `fotoRuta?` (remota).

`fotoLocal` no debe enviarse al servidor como ruta útil; se usa para preparar una subida. `fotoRuta` apunta a un objeto privado.

### `ReporteRemotoDto`

Incluye campos del reporte y `autor_id`, `creado_en`, `particulares?` y `foto_ruta`. En sincronización de reportes propios, `autor_id` debe coincidir con la cuenta activa.

### `CoincidenciaDto`

`id`, `perdida_id`, `categoria`, `zona`, `fecha_evento`, `puntaje`, `motivos`. No contiene descripción detallada, atributos particulares ni foto del candidato.

### `SolicitudDto`

`id`, `coincidencia_id`, `perdida_id`, `hallazgo_id`, `explicacion`, `estado`, `solicitante_id`; opcional `nombre_solicitante` en vista de encargado.

## 5. Enumeraciones y validaciones

| Dominio | Valores / validación |
|---|---|
| `TipoReporte` | `PERDIDO`, `ENCONTRADO`. |
| `EstadoReporte` | `ACTIVO`, `CANCELADO`, `EN_CUSTODIA`, `RECUPERADO`. |
| Estado remoto solicitud | `PENDIENTE`, `APROBADA`, `RECHAZADA`, `ENTREGADA`. |
| Estado local de envío solicitud | Incluye `PENDIENTE_LOCAL`, `PENDIENTE_ENVIO`; estados locales de error también pueden mostrarse en DAO. |
| Rol | `usuario`, `encargado`. |
| Categoría | Obligatoria, máximo 80 caracteres en validación cliente. |
| Descripción | Obligatoria, 10–500 caracteres. |
| Zona | Obligatoria, máximo 80 caracteres. |
| Referencia | Obligatoria, máximo 160 caracteres. |
| Marca/modelo/color | Opcionales, hasta 80 caracteres cada uno. |
| Área de hallazgo | Obligatoria para `ENCONTRADO`, hasta 120 caracteres. |
| Particularidad | Al menos una señal/accesorio/inscripción; cada una hasta 160 caracteres. |
| Fecha del evento | ISO date, no futura. |
| Explicación | Entre 10 y 1000 caracteres. |

## 6. Privacidad, acceso y retención

| Dato | Quién puede consultar según el diseño |
|---|---|
| Perfil | Usuario autenticado consulta su perfil por RLS; la función de encargado puede consultar nombre asociado a solicitudes. |
| Reporte completo | Autor; funciones específicas de encargado permiten acceso operativo a hallazgos. |
| Características particulares | Autor y encargado mediante política de `reporte_detalles`; comparación ejecutada dentro del servidor. |
| Candidato | Solicitante recibe únicamente resumen autorizado vía coincidencia. |
| Explicación de solicitud | Solicitante y encargado según RLS. |
| Foto | Bucket privado; propietario o encargado según política. |
| Registro de entrega | Destinatario y encargado. |

La migración configura permisos, pero este documento no sustituye la comprobación de las políticas efectivamente desplegadas. No hay política de retención/eliminación funcional descrita; debe acordarse con la institución antes del piloto.

## 7. Referencias de implementación

- Room: `app/src/main/java/com/example/uptencuentra/data/local/`
- Migraciones Room: `app/src/main/java/com/example/uptencuentra/data/local/Migraciones.kt`
- Entidades: `app/src/main/java/com/example/uptencuentra/data/local/entity/`
- DTO/API: `app/src/main/java/com/example/uptencuentra/data/model/` y `data/api/SupabaseApi.kt`
- Esquemas exportados Room: `app/schemas/`
- Esquema backend: `supabase/migrations/20261112_cuentas_fotos_recuperacion.sql`
- [SAD](SAD.md) · [SRS](SRS.md)
