# SAD — Documento de arquitectura de software

**Sistema:** UPT Encuentra
**Estilo:** aplicación Android nativa por capas, MVVM y Repository; backend administrado mediante Supabase.
**Estado:** describe la implementación del repositorio, no una arquitectura objetivo de producción.

## 1. Propósito y alcance

Este documento describe los límites, componentes, despliegue, persistencia, seguridad y flujos de la solución. El cliente está en `app/`; migración, seed y consultas de comprobación están en `supabase/`.

### Decisiones arquitectónicas

| Decisión | Motivo |
|---|---|
| Kotlin + Jetpack Compose | Interfaz Android declarativa y tipada. |
| MVVM + StateFlow | Separar estado/presentación de UI y operaciones de dominio/datos. |
| Repository con Room como fuente reactiva local | Mantener UI utilizable offline para los reportes propios y persistir pendientes. |
| WorkManager para sincronización | Programar trabajo durable asociado a conectividad; no depender de una pantalla abierta. |
| Supabase Auth + PostgreSQL/RPC + RLS | Autenticar cuentas, validar operaciones sensibles en servidor y restringir acceso por fila/rol. |
| Bucket privado | Evitar URL pública de fotos y autorizar descarga con token. |
| Coincidencia determinista | Regla local replicable sin modelo externo; mantiene la prueba de propiedad como proceso humano. |

## 2. Contexto y contenedores

```mermaid
flowchart LR
    subgraph Dispositivo["Dispositivo Android (API 26+)"]
        UI["Compose UI"]
        VM["ViewModels / StateFlow"]
        DOM["Dominio\nmodelos, validación,\nMotorCoincidencias"]
        REPO["Repositories"]
        ROOM[("Room")]
        WORK["WorkManager\nSyncWorker"]
        PHOTO["AlmacenFotos\narchivos privados"]
        UI --> VM --> DOM
        VM --> REPO
        REPO <--> ROOM
        REPO --> WORK
        WORK --> REPO
        REPO --> PHOTO
    end
    subgraph Supabase["Proyecto Supabase"]
        AUTH["Auth"]
        RPC["PostgreSQL\nRLS + funciones RPC"]
        OBJ[("Storage privado\nfotos-reportes")]
    end
    REPO <-->|Retrofit / JSON| RPC
    REPO <-->|REST Auth| AUTH
    PHOTO <-->|JPEG autenticado| OBJ
```

### Límites de confianza

- El dispositivo controla datos locales y UI; no se considera autoridad para otorgar roles ni aprobar entregas.
- El backend es la autoridad para autorización, coincidencias de cuentas reales, transiciones de estado y registro de entrega.
- Las respuestas de coincidencias son resúmenes. El RPC consulta características privadas dentro del servidor, pero no las devuelve al solicitante.
- La clave publicable cliente identifica el proyecto; no sustituye la autorización del token de usuario ni las políticas RLS.

## 3. Organización por capas

| Capa | Responsabilidad | Componentes representativos |
|---|---|---|
| Presentación | Pantallas, navegación, estado UI y acciones | `ui/screens`, `ui/viewmodel`, `navigation` |
| Dominio | Modelos y reglas independientes de UI/API | `domain/model`, `domain/validation`, `MotorCoincidencias`, interfaces de repositorio |
| Datos locales | Entidades, DAOs, Room y migraciones | `data/local/entity`, `dao`, `AppDatabase`, `Migraciones` |
| Datos remotos | Contrato Retrofit, DTO, adapter y auth | `data/api`, `data/model`, `data/auth` |
| Coordinación | Guardado offline, sincronización, fotos | `data/repository`, `data/sync`, `data/photos` |
| Inyección y aplicación | Construcción del grafo y arranque | `di`, `UPTApplication`, `MainActivity` |

### Diagrama de dependencias

```mermaid
flowchart TD
    Screen["Screen (Compose)"] --> VM["ViewModel"]
    VM --> DomainRepo["Repository interface / dominio"]
    Impl["Repository implementation"] -. implementa .-> DomainRepo
    Impl --> DAO["DAO / Room"]
    Impl --> Adapter["Supabase adapter / Retrofit"]
    Impl --> Sync["SyncWorker / sincronizadores"]
    Sync --> DAO
    Sync --> Adapter
    Adapter --> API["Supabase API"]
    API --> Backend["Auth / RPC / Storage"]
```

## 4. Componentes y responsabilidades

### Interfaz y ViewModels

Compose dibuja pantallas y recoge flujos de estado. ViewModels ejecutan operaciones de repositorio y publican estados para formularios, reportes, detalle, coincidencias, solicitudes y pantalla de encargado. La navegación define rutas para login, inicio, reportes, detalle, coincidencias, verificación, recuperación y encargado.

### Dominio

- `Reporte` preserva identidad, estado y versión; expone transición de cancelación.
- `ValidarReporte` verifica campos, fecha futura, límite de longitud, característica particular requerida y foto obligatoria en un hallazgo.
- `MotorCoincidencias` proporciona una regla local usada en modo demostración.
- Interfaces de repositorio limitan acoplamiento del dominio a Room/Retrofit.

### Repositorio y base local

`OfflineFirstReporteRepository` guarda un reporte y su pendiente en una transacción Room. Los flujos de observación se filtran por cuenta. En una sesión de demostración, se evita publicar datos hacia Supabase. `RecuperacionRepository` persiste coincidencias y solicitudes, y en modo real usa RPC/API protegidas.

Room contiene `reportes`, `pendientes`, `coincidencias` y `solicitudes`. Migraciones versionadas mantienen compatibilidad entre versiones locales. La versión actual de la base es 3.

### Sincronizador

`SyncWorker` verifica la cuenta que disparó el trabajo. `SincronizadorReportes` procesa pendientes, obtiene token válido, sube fotos antes del reporte, descarga páginas de reportes propios, envía solicitudes y refresca los estados. Las operaciones aplican comprobaciones de cuenta/versión para no sustituir una versión local más reciente con una respuesta remota antigua. Errores de red/transitorios solicitan reintento; errores de sesión y otros errores se reportan como estado explícito.

### Backend

La migración `20261112_cuentas_fotos_recuperacion.sql` configura perfiles, características privadas, coincidencias, solicitudes, custodia, entregas, políticas RLS, funciones RPC y bucket privado. Las operaciones privilegiadas se realizan en funciones SQL con validación de `auth.uid()`/rol y `search_path` controlado.

## 5. Flujos de ejecución

### 5.1 Crear reporte online u offline

```mermaid
sequenceDiagram
    actor U as Usuario
    participant UI as Compose / ViewModel
    participant R as Repository
    participant DB as Room
    participant W as WorkManager
    participant S as Supabase
    U->>UI: Completa formulario
    UI->>UI: Validar campos
    UI->>R: guardar(reporte)
    R->>DB: Transacción: insertar reporte + pendiente
    DB-->>UI: Observación reactiva
    R->>W: Programar por cuenta
    Note over W,S: Cuando hay red y sesión válida
    W->>S: Subir foto (si aplica)
    W->>S: guardar_reporte
    S-->>W: Reporte confirmado
    W->>DB: Aplicar respuesta y retirar solo pendiente confirmado
```

### 5.2 Coincidencias y recuperación

```mermaid
sequenceDiagram
    actor P as Persona que perdió objeto
    participant A as App
    participant B as Backend
    actor E as Encargado
    P->>A: Buscar candidatos
    A->>B: buscar_coincidencias(reporte propio)
    B->>B: Comparar datos particulares en privado
    B-->>A: categoría, zona, fecha, puntaje, motivos
    P->>A: Enviar explicación
    A->>B: solicitar_recuperacion
    B->>B: Validar coincidencia y disponibilidad
    E->>B: Registrar recepción
    E->>B: Aprobar tras verificación presencial
    E->>B: Confirmar devolución tras nueva verificación
    B-->>A: Estados y entrega actualizados
```

En modo demostración, el motor local compara reportes del dispositivo; este modo no representa autorización remota ni prueba de seguridad del backend.

## 6. Modelo de datos y persistencia

### Entidades del backend

- `perfiles`: identidad, nombre, correo y rol.
- `reportes`: información general, autor, tipo, fecha, ubicación, características generales y estado.
- `reporte_detalles`: atributos particulares y ruta de foto, con permisos restringidos.
- `coincidencias`: vínculo de candidato y resumen presentado al titular.
- `solicitudes_recuperacion`: explicación y estado del reclamo.
- `custodias`: registro de recepción del hallazgo.
- `entregas`: registro de la devolución.

`public.reportes` es una tabla preexistente a la migración documentada; la migración la modifica y usa, pero no contiene un `CREATE TABLE` inicial para esa tabla. Ver [diccionario de datos](DICCIONARIO_DATOS.md) para el contrato conocido y sus límites.

### Consistencia

- IDs estables para que reintentos no dupliquen una operación ya aceptada.
- Versionado del reporte para proteger cambios de estado.
- Escritura atómica de reporte y pendiente local.
- Confirmación condicional de la pendiente por ID, versión y cuenta.
- Restricciones de unicidad para limitar solicitudes activas/aprobadas.
- Transacciones SQL al cambiar estados y registrar entrega.

## 7. Seguridad y privacidad

1. **Autenticación:** Supabase Auth; sesión/tokens persistidos mediante almacenamiento cifrado basado en Android Keystore. No se guarda contraseña.
2. **Autorización:** tablas remotas restringidas por RLS; la app no establece el rol de usuario. Las operaciones de encargado verifican el rol en backend.
3. **Mínimo privilegio:** coincidencias no devuelven atributos privados ni foto al reclamante; foto se almacena en bucket no público.
4. **Integridad de imagen:** cliente valida imagen, genera JPEG reducido, valida tamaño y usa hash para ruta; backend comprueba ruta y objeto.
5. **Aislamiento local:** consultas principales filtran por `cuentaId`; los datos de demostración sin cuenta no se envían automáticamente.
6. **Autorización transaccional:** RPC valida dueño, rol, estado, versión, existencia de custodia y confirmación de verificación.
7. **Riesgos restantes:** dispositivo rooteado/comprometido, exposición por capturas, abuso de cuenta encargada, mala configuración del proyecto Supabase, políticas desplegadas distintas a la migración y retención de datos requieren mitigación operativa.

## 8. Despliegue y configuración

```mermaid
flowchart TB
    DEV[Android Studio / Gradle] --> APK[APK Android]
    CONF[local.properties\nURL + clave publicable] --> APK
    MIG[SQL de migración] --> DB[(Proyecto Supabase)]
    SEED[Seed opcional de exposición] --> DB
    APK -->|HTTPS| DB
    APK -->|HTTPS autenticado| AUTH[Supabase Auth]
    APK -->|HTTPS privado| ST[Storage]
```

- `minSdk = 26`; compilar desde Android Studio o Gradle Wrapper.
- Copiar la configuración de `local.properties.example` a `local.properties`; este archivo es local y no se publica.
- Aplicar la migración SQL con permisos administrativos del entorno Supabase.
- El bucket `fotos-reportes` debe permanecer privado; revisar políticas después de migrar.
- `seed_exposicion.sql` es opcional, depende de dos cuentas preexistentes y no debe usarse como seed de producción.
- La cuenta encargada se asigna mediante administración, separada del registro.

## 9. Pruebas y estrategia de calidad

El repositorio tiene pruebas unitarias para dominio/motor, mapper, migraciones, repositorio Room y sincronización; además contiene pruebas instrumentadas Android. `docs/IMPLEMENTACION_Y_PRUEBA.md` registra compilación debug, 29 pruebas Kotlin/Room/sincronización/motor y lint Android como correctos en la verificación descrita allí. Esa nota también aclara que no se realizó prueba manual completa de dos cuentas ni instalación en emulador durante esa verificación.

Para una liberación institucional hacen falta adicionalmente:

- prueba manual de extremo a extremo con dos usuarios reales y un encargado;
- verificación negativa RLS en cada rol y rutas de fotos;
- migración desde una copia real de datos, y rollback/recuperación;
- evaluación de accesibilidad y rendimiento en dispositivos objetivo;
- pruebas de carga y cuotas de backend; y
- verificación de políticas del proyecto remoto contra la migración versionada.

## 10. Decisiones y límites conocidos

- No hay microservicios: el backend es Supabase y la lógica sensible está en PostgreSQL/RPC.
- No hay sincronización bidireccional de un catálogo global de hallazgos a los clientes ordinarios; el servidor entrega resúmenes de candidatos y el encargado tiene operaciones dedicadas.
- La búsqueda real necesita conectividad; los resultados almacenados pueden observarse localmente, pero no se calculan candidatos nuevos desde una cuenta real offline.
- No se implementan push, chat, geolocalización, IA, restauración de contraseña, autenticación Google ni panel web.
- La cifra de cobertura, SLA, carga máxima y disponibilidad no está especificada ni medida.

## Referencias

- [README](../README.md)
- [SRS](SRS.md)
- [Diccionario de datos](DICCIONARIO_DATOS.md)
- [Implementación y prueba](IMPLEMENTACION_Y_PRUEBA.md)
- [Estudio de factibilidad](ESTUDIO_FACTIBILIDAD.md)
