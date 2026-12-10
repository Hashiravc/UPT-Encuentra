# SAD — Documento de arquitectura de software

**Sistema:** UPT Encuentra
**Versión:** 2.0
**Estado:** descripción de la implementación actual y de las validaciones que todavía quedan pendientes.

> Este documento se preparó como parte del proyecto académico. Resume las decisiones que fuimos tomando al implementar la aplicación; por eso, cuando no contamos con mediciones o pruebas suficientes, lo indicamos en lugar de presentar esos datos como resultados.

## Índice general

1. [Introducción](#1-introducción)
   - [1.1 Propósito](#11-propósito)
   - [1.2 Alcance](#12-alcance)
   - [1.3 Definiciones, siglas y abreviaturas](#13-definiciones-siglas-y-abreviaturas)
   - [1.4 Referencias](#14-referencias)
   - [1.5 Visión general](#15-visión-general)
2. [Representación arquitectónica](#2-representación-arquitectónica)
   - [2.1 Escenarios](#21-escenarios)
   - [2.2 Vista lógica](#22-vista-lógica)
   - [2.3 Vista del proceso](#23-vista-del-proceso)
   - [2.4 Vista del desarrollo](#24-vista-del-desarrollo)
   - [2.5 Vista física](#25-vista-física)
3. [Objetivos y limitaciones arquitectónicas](#3-objetivos-y-limitaciones-arquitectónicas)
   - [3.1 Disponibilidad](#31-disponibilidad)
   - [3.2 Seguridad](#32-seguridad)
   - [3.3 Adaptabilidad](#33-adaptabilidad)
   - [3.4 Rendimiento](#34-rendimiento)
4. [Análisis de requerimientos](#4-análisis-de-requerimientos)
   - [4.1 Requerimientos funcionales](#41-requerimientos-funcionales)
   - [4.2 Requerimientos no funcionales](#42-requerimientos-no-funcionales)
5. [Vista de casos de uso](#5-vista-de-casos-de-uso)
   - [5.1 Actores](#51-actores)
   - [5.2 Casos de uso](#52-casos-de-uso)
   - [5.3 Reglas de negocio](#53-reglas-de-negocio)
   - [5.4 Especificación de los casos centrales](#54-especificación-de-los-casos-centrales)
6. [Vista lógica](#6-vista-lógica)
   - [6.1 Diagrama contextual](#61-diagrama-contextual)
   - [6.2 Capas MVVM](#62-capas-mvvm)
7. [Vista de procesos](#7-vista-de-procesos)
   - [7.1 Diagrama de proceso actual](#71-diagrama-de-proceso-actual)
   - [7.2 Diagrama de proceso propuesto](#72-diagrama-de-proceso-propuesto)
8. [Vista de despliegue](#8-vista-de-despliegue)
   - [8.1 Diagrama de contenedor](#81-diagrama-de-contenedor)
9. [Vista de implementación](#9-vista-de-implementación)
   - [9.1 Diagrama de componentes](#91-diagrama-de-componentes)
   - [9.2 Estructura de paquetes](#92-estructura-de-paquetes)
   - [9.3 Plan de implementación por fases](#93-plan-de-implementación-por-fases)
10. [Vista de datos](#10-vista-de-datos)
   - [10.1 Diagrama entidad-relación](#101-diagrama-entidad-relación)
11. [Calidad](#11-calidad)
   - [11.1 Escenario de seguridad](#111-escenario-de-seguridad)
   - [11.2 Escenario de usabilidad](#112-escenario-de-usabilidad)
   - [11.3 Escenario de adaptabilidad](#113-escenario-de-adaptabilidad)
   - [11.4 Escenario de disponibilidad](#114-escenario-de-disponibilidad)
   - [11.5 Escenario de testabilidad](#115-escenario-de-testabilidad)

## 1. Introducción

### 1.1 Propósito

El propósito de este documento es explicar cómo está organizada UPT Encuentra y cómo se relacionan sus partes. Lo usamos para describir la arquitectura que implementamos, apoyar las pruebas y dejar una referencia para los siguientes cambios del proyecto.

### 1.2 Alcance

UPT Encuentra es una aplicación Android para registrar objetos perdidos o encontrados, sugerir coincidencias y dar seguimiento a una solicitud de recuperación. La solución combina la aplicación móvil con servicios de Supabase. La comparación semántica se realiza en una Edge Function que utiliza OpenAI para generar embeddings y PostgreSQL con pgvector para comparar candidatos.

El alcance incluye:

- acceso con correo y contraseña mediante Supabase Auth;
- reportes y persistencia local en Room;
- sincronización con WorkManager cuando hay conectividad;
- fotos de hallazgos en un bucket privado;
- coincidencias semánticas para cuentas conectadas y comparación local sencilla en modo demostración;
- solicitudes de recuperación, recepción del objeto y registro de entrega por un encargado.

No se considera una solución de inventario institucional, no confirma automáticamente la propiedad del objeto y no incluye chat, aplicación web, GPS, notificaciones push ni una disponibilidad garantizada. Las alertas disponibles son revisiones periódicas locales, sujetas a permisos y a las restricciones de Android.

### 1.3 Definiciones, siglas y abreviaturas

| Término | Significado en este documento |
|---|---|
| Reporte perdido | Registro de una persona que busca un objeto (`PERDIDO`). |
| Hallazgo | Reporte de un objeto encontrado (`ENCONTRADO`). Para publicarlo se solicita foto y área de entrega. |
| Características particulares | Señal, accesorio o inscripción que ayuda a reconocer un objeto y no se muestra en el resumen de coincidencias. |
| Coincidencia | Candidato sugerido por similitud semántica; no es una confirmación de propiedad. |
| Solicitud | Explicación privada que una persona envía para reclamar un candidato. |
| Encargado | Usuario al que la administración asignó el rol autorizado para recibir objetos y resolver solicitudes. |
| MVVM | Patrón que separa la vista, el ViewModel y el modelo/datos. |
| Room | Biblioteca Android usada como base de datos local sobre SQLite. |
| WorkManager | Biblioteca Android que programa tareas durables, como la sincronización. |
| RLS | *Row Level Security*: políticas de PostgreSQL que controlan el acceso a filas. |
| RPC | Función remota de PostgreSQL expuesta para operaciones concretas. |
| Edge Function | Función de servidor administrada por Supabase; en este proyecto conecta la búsqueda con el servicio de embeddings. |
| pgvector | Extensión PostgreSQL usada para guardar y comparar vectores. |
| Embedding | Representación numérica de texto utilizada para calcular similitud semántica. |
| Offline first | Enfoque en el que la aplicación lee y conserva información local, y sincroniza los cambios cuando puede. |

### 1.4 Referencias

- [README del proyecto](../README.md)
- [Especificación de requisitos (SRS)](Informe_SRS.md)
- [Diccionario de datos](Diccionario_datos.md)
- [Implementación y pruebas](IMPLEMENTACION_Y_PRUEBA.md)
- [Coincidencias con OpenAI y pgvector](COINCIDENCIAS_IA.md)
- Migraciones de Supabase: `supabase/migrations/`
- Código Android: `app/src/main/java/com/example/uptencuentra/`

### 1.5 Visión general

La aplicación está desarrollada en Kotlin con Jetpack Compose y organiza la presentación mediante MVVM. Los ViewModels utilizan repositorios; Room conserva la información local y Retrofit se comunica con Supabase. Hilt construye las dependencias y WorkManager ejecuta la sincronización fuera de las pantallas.

Las operaciones sensibles no dependen solamente de la interfaz Android: el backend valida la sesión, la propiedad de los reportes y el rol del encargado. En una búsqueda conectada, la función del servidor compara hasta 40 candidatos compatibles y devuelve como máximo cinco resúmenes. Si la función de IA no está disponible por ciertos errores del servicio, la aplicación puede usar el método de comparación anterior; en demostración sin conexión se usa el motor local.

## 2. Representación arquitectónica

### 2.1 Escenarios

Los escenarios principales que guiaron la arquitectura son:

1. Una persona registra una pérdida o un hallazgo. La aplicación guarda el reporte en Room y lo deja en una cola persistente.
2. Cuando hay red y una sesión válida, WorkManager sube primero la foto (si corresponde) y después sincroniza el reporte.
3. Una persona busca candidatos para una pérdida. El servidor valida que el reporte le pertenezca y responde con información resumida.
4. La persona envía una explicación privada. El encargado recibe el objeto, revisa el caso presencialmente y registra la entrega.
5. Si el dispositivo no tiene red, la persona puede conservar reportes locales; la búsqueda remota y las acciones del encargado quedan pendientes de conectividad.

### 2.2 Vista lógica

La solución se organiza en presentación, dominio, datos locales, servicios remotos y coordinación. La interfaz no consulta directamente Supabase: las acciones pasan por ViewModels y repositorios. El servidor mantiene las reglas de autorización y los cambios de estado que no deben decidirse únicamente desde el dispositivo.

```mermaid
flowchart LR
    U["Usuario o encargado"] --> APP["Aplicación Android"]
    APP --> LOCAL[("Room")]
    APP --> SYNC["WorkManager y sincronizadores"]
    SYNC --> SB["Supabase: Auth, PostgreSQL y Storage"]
    APP --> EDGE["Edge Function de coincidencias"]
    EDGE --> PG["PostgreSQL y pgvector"]
    EDGE --> OAI["OpenAI Embeddings"]
    SB --> APP
    EDGE --> APP
```

### 2.3 Vista del proceso

El proceso considerado en el proyecto parte de una coordinación manual: una persona comunica que perdió algo, consulta si alguien lo encontró y debe ponerse de acuerdo directamente para revisar el objeto. No contamos con un levantamiento formal del procedimiento institucional anterior, así que el diagrama actual representa el problema que motivó el proyecto y no una medición de todos los procesos de la UPT.

Con la aplicación, la publicación, búsqueda y solicitud quedan registradas. La recuperación sigue necesitando revisión presencial de un encargado; la app ayuda a coordinar, pero no reemplaza esa validación.

### 2.4 Vista del desarrollo

El proyecto está organizado en un módulo Android (`app/`), documentación (`docs/`), migraciones y funciones de Supabase (`supabase/`) y scripts de apoyo (`server/`). En Android se separan pantallas, ViewModels, modelos de dominio, repositorios, acceso a datos, sincronización e inyección de dependencias. Las pruebas unitarias, instrumentadas y de la Edge Function se encuentran junto a sus módulos correspondientes.

La estructura no es un conjunto de microservicios propios. El backend se apoya en Supabase y en una Edge Function para la búsqueda semántica.

### 2.5 Vista física

La parte cliente corre en un teléfono o emulador Android con API 26 o superior. Requiere internet para autenticarse por primera vez y para usar funciones remotas. Supabase aloja autenticación, PostgreSQL, Storage privado y la función de coincidencias; esta función utiliza la clave de OpenAI guardada como secreto del servidor.

El código configura `minSdk = 26` y `targetSdk = 37`. No se ha definido ni medido un SLA para los servicios remotos. En el repositorio se encuentra la configuración de cliente de Supabase; las claves administrativas y la clave de OpenAI no deben incluirse en la aplicación.

## 3. Objetivos y limitaciones arquitectónicas

### 3.1 Disponibilidad

Se busca que los reportes ya guardados sigan visibles desde Room y que los nuevos reportes puedan conservarse localmente cuando se pierde la conexión. WorkManager vuelve a intentar operaciones que fallan por causas transitorias. Esto no hace que todas las funciones estén disponibles sin internet: la búsqueda remota, la autenticación inicial y el trabajo del encargado requieren conexión.

No se promete continuidad frente a una caída de Supabase, OpenAI o el proveedor de red. La disponibilidad real depende de esos servicios y aún no se ha medido.

### 3.2 Seguridad

La arquitectura aplica autenticación con Supabase Auth, políticas RLS, autorización del rol de encargado en el servidor y almacenamiento privado de fotografías. Las funciones de búsqueda devuelven un resumen y no envían los detalles particulares o las fotos a OpenAI. La clave publicable identifica el proyecto, pero no sustituye al token de sesión ni a las políticas del backend.

La seguridad también tiene límites: un dispositivo comprometido, una cuenta encargada mal utilizada o una configuración remota distinta de las migraciones pueden exponer datos. Por eso las políticas desplegadas deben comprobarse antes de una puesta en producción.

### 3.3 Adaptabilidad

La separación por capas permite cambiar pantallas sin reescribir el acceso a datos, y mantener implementaciones locales y remotas detrás de repositorios. Room tiene migraciones versionadas (la versión actual es 4) y Supabase tiene migraciones SQL. La búsqueda semántica está aislada en una Edge Function, por lo que su proveedor o parámetros podrían revisarse sin introducir la clave de OpenAI en el cliente.

Como el proyecto aún es un MVP académico, cambios en el contrato de datos requieren actualizar DTO, mapper, persistencia, migraciones y pruebas. Esa separación ayuda, pero no elimina el trabajo de compatibilidad.

### 3.4 Rendimiento

Para evitar procesar candidatos irrelevantes, PostgreSQL filtra primero por categoría, fecha y compatibilidad de marca/modelo. La búsqueda semántica considera hasta 40 hallazgos compatibles, usa vectores de 512 dimensiones y presenta como máximo cinco resultados. La generación de embeddings es diferida y se reutiliza mientras no cambie la huella del texto indexado.

El umbral semántico configurado es 0.78. Es una decisión inicial probada con ejemplos sintéticos, no un resultado de evaluación con una muestra amplia de reportes reales. No se cuenta con mediciones de latencia, carga máxima ni consumo en una red móvil representativa.

## 4. Análisis de requerimientos

### 4.1 Requerimientos funcionales

| ID | Requerimiento funcional | Estado conocido |
|---|---|---|
| RF-01 | Registrar e iniciar/cerrar sesión con correo y contraseña. | Implementado con Supabase Auth. |
| RF-02 | Crear reportes perdidos y encontrados con sus datos generales y características particulares. | Implementado con validación en cliente y servidor. |
| RF-03 | Exigir foto y área de entrega al registrar un hallazgo. | Implementado; las fotos se guardan en Storage privado. |
| RF-04 | Consultar reportes propios y conservarlos localmente. | Implementado con Room y consultas separadas por cuenta. |
| RF-05 | Guardar reportes y pendientes sin conexión y sincronizarlos después. | Implementado con WorkManager. |
| RF-06 | Buscar coincidencias semánticas para una pérdida propia activa. | Implementado para cuentas conectadas con OpenAI y pgvector. |
| RF-07 | Mostrar solo un resumen del candidato, sin sus detalles particulares ni su foto. | Implementado mediante respuesta remota limitada. |
| RF-08 | Enviar una explicación de propiedad y consultar el estado de la solicitud. | Implementado; el envío puede quedar pendiente de conexión. |
| RF-09 | Permitir que un encargado registre recepción y resuelva una solicitud. | Implementado mediante operaciones remotas que requieren autorización. |
| RF-10 | Confirmar una entrega, actualizar los reportes y cerrar solicitudes incompatibles. | Implementado en la lógica del servidor; requiere validación presencial. |
| RF-11 | Revisar periódicamente coincidencias y mostrar alertas locales si el usuario las habilita. | Implementado como revisión local; no es una notificación push. |

### 4.2 Requerimientos no funcionales

| ID | Requerimiento | Consideración / verificación |
|---|---|---|
| RNF-01 Seguridad | Restringir reportes, solicitudes, detalles y fotos según identidad y rol. | Revisar RLS y Storage en el proyecto desplegado. |
| RNF-02 Privacidad | No exponer detalles particulares del hallazgo al reclamante ni enviarlos al proveedor de embeddings. | La búsqueda envía solamente texto público de descripción y atributos generales. |
| RNF-03 Continuidad local | Conservar reportes pendientes hasta recibir confirmación de sincronización. | Verificado mediante pruebas de repositorio y sincronización descritas en el informe de pruebas. |
| RNF-04 Consistencia | No mezclar información de cuentas ni confirmar una versión local distinta de la enviada. | El sincronizador comprueba cuenta, ID y versión. |
| RNF-05 Compatibilidad | Ejecutarse en Android API 26 o superior. | Configurado en Gradle; falta validar en una gama representativa de dispositivos. |
| RNF-06 Mantenibilidad | Separar interfaz, dominio, persistencia y comunicación remota. | Se implementa con MVVM, repositorios, adapters e inyección Hilt. |
| RNF-07 Usabilidad | Facilitar la publicación y seguimiento desde pantallas móviles en español. | El flujo existe; falta evaluación formal con usuarios. |
| RNF-08 Rendimiento | Limitar el número de candidatos y evitar regenerar embeddings sin cambios en el texto. | Implementado; todavía falta medir latencia con datos y carga reales. |
| RNF-09 Disponibilidad | Permitir trabajo local cuando ciertos servicios no están disponibles. | Solo aplica a lectura y reportes locales; las operaciones remotas necesitan red. |
| RNF-10 Accesibilidad | Mantener controles y mensajes utilizables con herramientas Android de accesibilidad. | Requiere una revisión específica con TalkBack y usuarios. |

## 5. Vista de casos de uso

### 5.1 Actores

| Actor | Responsabilidad |
|---|---|
| Usuario | Publicar una pérdida o hallazgo, buscar candidatos, enviar una solicitud y revisar su estado. |
| Encargado | Registrar la recepción física del objeto, revisar la solicitud y confirmar o rechazar la entrega después de verificarla. |
| Administrador de Supabase | Configurar el proyecto y asignar o retirar el rol de encargado; no realiza estas tareas desde la app. |
| Supabase y OpenAI | Proveer autenticación, persistencia, almacenamiento privado y generación de embeddings, respectivamente. Son servicios externos, no actores humanos. |

### 5.2 Casos de uso

| ID | Caso de uso | Actor principal | Resultado |
|---|---|---|---|
| CU-01 | Publicar reporte | Usuario | Reporte visible localmente y pendiente o completado en el servidor. |
| CU-02 | Buscar coincidencias | Usuario | Lista de candidatos resumidos para una pérdida propia. |
| CU-03 | Solicitar recuperación | Usuario | Solicitud privada registrada o conservada para envío. |
| CU-04 | Recibir y entregar objeto | Encargado | Estados actualizados y entrega registrada después de validación presencial. |
| CU-05 | Sincronizar información | Usuario / aplicación | Cambios locales enviados y estados remotos actualizados en Room. |

### 5.3 Reglas de negocio

1. Cada reporte mantiene un ID estable y una versión; no se edita libremente una vez publicado.
2. Para publicar un reporte se requiere al menos una característica particular: señal, accesorio o inscripción.
3. Un hallazgo requiere fotografía y área de entrega; la foto permitida es JPEG y el servidor limita su tamaño a 5 MiB.
4. La fecha del evento no puede ser futura.
5. Una búsqueda real solo se realiza sobre una pérdida propia activa y requiere conexión.
6. La búsqueda remota usa descripción y atributos generales; no utiliza fotos ni características particulares privadas para crear embeddings.
7. Los candidatos se filtran por compatibilidad y por umbral semántico. El puntaje ordena sugerencias, no representa probabilidad de propiedad.
8. La explicación de una solicitud debe tener entre 10 y 1000 caracteres.
9. El rol `encargado` se asigna administrativamente y se vuelve a validar en las operaciones del servidor.
10. La aprobación y entrega requieren revisión presencial; registrar una coincidencia no demuestra que la persona sea propietaria.
11. La confirmación de entrega actualiza los reportes relacionados y cierra solicitudes incompatibles en una operación del servidor.
12. Las operaciones de recepción y entrega no se realizan sin conexión.

### 5.4 Especificación de los casos centrales

#### CU-01 — Publicar reporte

- **Actor:** usuario autenticado; el modo de demostración permite probar el flujo local.
- **Precondición:** la aplicación está abierta y hay un espacio de trabajo seleccionado.
- **Flujo principal:** elegir perdido o encontrado → completar los campos → validar fecha y particularidad → adjuntar foto si es hallazgo → guardar en Room → programar sincronización para una cuenta conectada.
- **Alternativas:** si faltan datos, la interfaz muestra la validación; sin red, el reporte se conserva pendiente; si se cancela antes de guardar, no se crea.
- **Postcondición:** el reporte queda visible en el espacio local y se envía al recuperar conectividad cuando corresponda.

#### CU-02 — Buscar coincidencias

- **Actor:** usuario dueño de una pérdida.
- **Precondición:** la pérdida está activa; para una cuenta real debe estar sincronizada y la persona debe tener conexión.
- **Flujo principal:** abrir el detalle → solicitar búsqueda → el servidor verifica identidad y estado → filtra hallazgos compatibles → reutiliza o genera embeddings → compara con pgvector → devuelve hasta cinco resúmenes → Room guarda los resultados.
- **Alternativas:** sin conexión no se obtienen candidatos nuevos; si falla la función de IA con errores temporales determinados, se intenta el comparador anterior; un error de autorización se comunica como error y no se presenta como búsqueda exitosa.
- **Postcondición:** se muestran candidatos resumidos, sin los detalles privados del hallazgo.

#### CU-03 — Solicitar recuperación

- **Actor:** usuario dueño de la pérdida.
- **Precondición:** existe una coincidencia disponible.
- **Flujo principal:** elegir candidato → redactar explicación → validar longitud → guardar solicitud → enviarla o dejarla pendiente → consultar su estado más adelante.
- **Alternativas:** si la solicitud ya no es válida o el candidato cambió de estado, el servidor rechaza la operación; la solicitud no debe mostrarse como aprobada.
- **Postcondición:** la solicitud queda registrada localmente y, al sincronizar, en estado pendiente del servidor.

#### CU-04 — Recibir y entregar objeto

- **Actor:** encargado autorizado.
- **Precondición:** sesión activa con rol encargado, hallazgo disponible y una solicitud para revisar.
- **Flujo principal:** registrar recepción y área → revisar presencialmente el objeto y la explicación → aprobar o rechazar → al momento de devolverlo, confirmar la entrega → el servidor registra la operación y actualiza estados relacionados.
- **Alternativas:** sin rol, sin custodia, con reporte inactivo o sin verificación presencial, no se permite completar la transición.
- **Postcondición:** queda un registro de la entrega y los reportes y solicitudes relacionados reflejan el resultado.

## 6. Vista lógica

### 6.1 Diagrama contextual

El diagrama muestra las personas y servicios que interactúan con la aplicación. La comparación semántica ocurre en el backend; Android no contiene la clave privada de OpenAI. El modo demostración es un camino local separado de las cuentas remotas.

```mermaid
flowchart LR
    U["Usuario"] -->|"reportes, búsquedas y solicitudes"| APP["UPT Encuentra"]
    E["Encargado"] -->|"recepción y resolución"| APP
    APP <-->|"sesión y datos"| SB["Supabase Auth y PostgreSQL"]
    APP <-->|"fotos privadas"| ST[("Supabase Storage")]
    APP <-->|"búsqueda autenticada"| FN["Edge Function"]
    FN <-->|"vectores y similitud"| PG["PostgreSQL + pgvector"]
    FN -->|"texto público para embeddings"| OPENAI["OpenAI"]
    APP <-->|"datos locales"| ROOM[("Room")]
    ADMIN["Administrador"] -->|"configura proyecto y roles"| SB
```

### 6.2 Capas MVVM

En el cliente, Compose representa las pantallas y los ViewModels mantienen su estado. El dominio contiene los modelos, validaciones y lógica de comparación local. Los repositorios coordinan Room y los servicios remotos; los adapters traducen los contratos de Supabase a los modelos que utiliza la aplicación.

```mermaid
flowchart TD
    UI["Pantallas Jetpack Compose"] --> VM["ViewModels y estado UI"]
    VM --> DOMAIN["Dominio: modelos, validación y reglas"]
    VM --> REPO["Interfaces de repositorio"]
    REPO -. implementadas por .-> IMPL["Repositorios de datos"]
    IMPL --> ROOM["Room: entidades y DAO"]
    IMPL --> ADAPTER["Adapters, DTO y Retrofit"]
    IMPL --> WORK["WorkManager y sincronizadores"]
    ADAPTER --> SUPABASE["Supabase Auth, RPC y Storage"]
    ADAPTER --> EDGE["Edge Function de coincidencias"]
    EDGE --> AI["OpenAI Embeddings"]
    EDGE --> DB["PostgreSQL y pgvector"]
    HILT["Hilt"] -. construye dependencias .-> VM
    HILT -. construye dependencias .-> IMPL
```

La lógica local de `MotorCoincidencias` sirve para la demostración. No debe confundirse con la búsqueda semántica que se ejecuta para cuentas conectadas.

## 7. Vista de procesos

### 7.1 Diagrama de proceso actual

Este diagrama describe el problema inicial que el equipo tomó como referencia: la coordinación informal depende de que quien perdió el objeto se entere del hallazgo y contacte a la persona o área que lo encontró. No representa un procedimiento institucional auditado.

```mermaid
flowchart LR
    A["Persona pierde un objeto"] --> B["Comunica o consulta de manera informal"]
    C["Otra persona encuentra el objeto"] --> D["Conserva el objeto o avisa a alguien"]
    B --> E{"¿Se logra relacionar pérdida y hallazgo?"}
    D --> E
    E -->|"No"| F["No hay seguimiento centralizado"]
    E -->|"Sí"| G["Coordinar una revisión manual"]
    G --> H["Verificar el objeto y devolverlo"]
```

### 7.2 Diagrama de proceso propuesto

La propuesta centraliza los reportes y el seguimiento, pero deja la confirmación de propiedad en manos de una persona encargada.

```mermaid
flowchart TD
    USER["Usuario"] --> FORM["Registra pérdida o hallazgo"]
    FORM --> LOCAL["Room guarda reporte y pendiente"]
    LOCAL --> ONLINE{"¿Hay conexión y sesión válida?"}
    ONLINE -->|"No"| WAIT["Conserva pendiente local"]
    WAIT --> ONLINE
    ONLINE -->|"Sí"| SYNC["WorkManager sincroniza reporte y foto"]
    SYNC --> SEARCH{"¿Es una pérdida activa?"}
    SEARCH -->|"Sí, usuario solicita búsqueda"| MATCH["Edge Function busca candidatos semánticos"]
    MATCH --> LIST["App presenta resúmenes"]
    LIST --> CLAIM["Usuario envía explicación privada"]
    CLAIM --> STAFF["Encargado revisa el caso y recibe el objeto"]
    STAFF --> VERIFY["Verificación presencial"]
    VERIFY --> DECIDE{"¿Se confirma la entrega?"}
    DECIDE -->|"No"| CLOSE["Rechaza o mantiene el caso según corresponda"]
    DECIDE -->|"Sí"| RETURN["Registra entrega en el servidor"]
    RETURN --> UPDATE["Actualiza estados y sincroniza Room"]
```

## 8. Vista de despliegue

### 8.1 Diagrama de contenedor

El cliente Android guarda datos en el dispositivo y se comunica por HTTPS con Supabase. La función de coincidencias recibe la sesión del usuario, consulta PostgreSQL y utiliza OpenAI únicamente para generar embeddings del texto permitido. El secreto del proveedor se configura en el servidor, no en el APK.

```mermaid
flowchart TB
    subgraph Android["Dispositivo Android (API 26 o superior)"]
        UI["App Kotlin / Compose"]
        DBLOCAL[("Room: reportes, solicitudes y pendientes")]
        JOB["WorkManager"]
        FILES["Archivos privados: fotos locales"]
        UI <--> DBLOCAL
        JOB --> DBLOCAL
        JOB --> FILES
        UI --> JOB
    end
    subgraph Cloud["Servicios remotos"]
        AUTH["Supabase Auth"]
        POSTGREST["PostgreSQL y RPC con RLS"]
        STORAGE[("Supabase Storage privado")]
        EDGE["Supabase Edge Function"]
        VECTOR["pgvector"]
    end
    OPENAI["OpenAI Embeddings"]
    UI <-->|"HTTPS, token de usuario"| AUTH
    JOB <-->|"HTTPS, token de usuario"| POSTGREST
    JOB <-->|"HTTPS, objeto privado"| STORAGE
    UI -->|"búsqueda autenticada"| EDGE
    EDGE -->|"valida sesión y candidato"| POSTGREST
    EDGE --> VECTOR
    EDGE -->|"texto general permitido"| OPENAI
    FILES -->|"subida después de recuperar conexión"| STORAGE
```

La migración `20261204_coincidencias_vectoriales.sql` configura la parte vectorial. La función `coincidencias-ia` debe desplegarse y tener configurado el secreto `OPENAI_API_KEY` en Supabase. La migración anterior configura perfiles, reportes, permisos, solicitudes y Storage privado. El esquema efectivo del proyecto remoto debe revisarse antes de repetir estos pasos en otra instancia.

## 9. Vista de implementación

### 9.1 Diagrama de componentes

```mermaid
flowchart LR
    subgraph Android["Módulo app"]
        SCREEN["ui/screens y navigation"]
        VM["ui/viewmodel"]
        MODEL["domain/model, validation y service"]
        REPO["data/repository"]
        LOCAL["data/local: Room, DAO y migraciones"]
        API["data/api y data/model"]
        SYNC["data/sync"]
        PHOTO["data/photos"]
        NOTICE["data/notifications"]
        DI["di: Hilt"]
        SCREEN --> VM
        VM --> MODEL
        VM --> REPO
        REPO --> LOCAL
        REPO --> API
        REPO --> SYNC
        SYNC --> LOCAL
        SYNC --> API
        SYNC --> PHOTO
        SYNC --> NOTICE
        DI -. configura .-> REPO
        DI -. configura .-> API
    end
    API --> AUTH["Supabase Auth / REST / RPC"]
    API --> EDGE["Edge Function coincidencias-ia"]
    PHOTO --> STORAGE["Supabase Storage privado"]
    EDGE --> DB["PostgreSQL / pgvector"]
    EDGE --> OPENAI["OpenAI"]
```

### 9.2 Estructura de paquetes

| Paquete o carpeta | Función principal |
|---|---|
| `ui/screens/`, `ui/components/` | Pantallas Compose y componentes reutilizables. |
| `ui/viewmodel/` | Estado y acciones de las pantallas. |
| `navigation/` | Rutas y navegación de la aplicación. |
| `domain/model/` | Modelos de reporte, sesión, coincidencia y solicitud. |
| `domain/validation/`, `domain/service/` | Validaciones, comparación local y programación de sincronización. |
| `domain/repository/` | Contratos que usa la presentación y el dominio. |
| `data/repository/` | Implementaciones que coordinan Room, sesión y operaciones remotas. |
| `data/local/` | Base Room, DAO, entidades y migraciones. |
| `data/api/`, `data/model/` | Retrofit, adapters, DTO y mapeadores. |
| `data/sync/` | Worker y sincronización de reportes/fotos. |
| `data/auth/`, `data/photos/`, `data/notifications/` | Sesión cifrada, fotos locales y alertas/revisión periódica. |
| `di/` | Configuración de dependencias con Hilt. |
| `supabase/migrations/` | Cambios versionados del esquema y permisos remotos. |
| `supabase/functions/coincidencias-ia/` | Edge Function y pruebas de la lógica de embeddings. |
| `server/` | Scripts locales de integración y evaluación; los secretos locales no se publican. |

### 9.3 Plan de implementación por fases

| Fase | Trabajo | Situación |
|---|---|---|
| 1. Base Android | Crear navegación, pantallas, sesión y estructura MVVM. | Implementada. |
| 2. Reportes locales | Validar formularios, persistir con Room y separar datos por cuenta. | Implementada; las migraciones Room llegan a versión 4. |
| 3. Sincronización y fotos | Encolar operaciones con WorkManager y usar Storage privado. | Implementada; hay pruebas de repositorio y sincronización. |
| 4. Recuperación | Añadir coincidencias, solicitudes, rol de encargado, custodia y entrega. | Implementada con reglas locales para demostración y operaciones remotas autorizadas. |
| 5. Búsqueda semántica | Integrar Edge Function, OpenAI Embeddings y pgvector. | Implementada; requiere continuar evaluando umbrales con datos representativos. |
| 6. Validación para piloto | Probar el recorrido completo con dos cuentas y un encargado, revisar RLS/Storage, accesibilidad y rendimiento. | Pendiente de una validación más amplia; no se considera cerrada por tener compilación y pruebas unitarias correctas. |

## 10. Vista de datos

### 10.1 Diagrama entidad-relación

El siguiente diagrama representa las entidades remotas relacionadas con identidad y recuperación. `public.reportes` ya existía antes de la migración incluida en el repositorio; por ello, su estructura efectiva debe confirmarse contra la instancia de Supabase. La información local en Room es una copia de trabajo y una cola de sincronización, no otra fuente autoritativa para las decisiones de entrega.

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
        uuid id PK
        text nombre
        text correo
        text rol
    }
    REPORTES {
        uuid id PK
        uuid autor_id FK
        text tipo
        text categoria
        text estado
        integer version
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
        text explicacion
        text estado
    }
    CUSTODIAS {
        uuid reporte_id PK,FK
        uuid recibido_por FK
        text area
    }
    ENTREGAS {
        uuid id PK
        uuid solicitud_id FK
        uuid entregado_por FK
        uuid entregado_a FK
    }
```

En el dispositivo, Room conserva `reportes`, `pendientes`, `coincidencias` y `solicitudes`. Los reportes y pendientes se asocian a una cuenta; la cola se confirma usando el ID, la versión y la cuenta correspondientes. La base local actual es `upt_encuentra.db`, versión 4. Los embeddings se almacenan en el esquema privado de PostgreSQL y no se descargan como parte de los resúmenes que ve el usuario.

Para los campos, restricciones y relaciones que no aparecen en el diagrama, consultar el [diccionario de datos](Diccionario_datos.md).

## 11. Calidad

Los escenarios de esta sección describen qué esperamos del sistema y cómo proponemos comprobarlo. No todos cuentan todavía con pruebas en dispositivos o servicios reales.

### 11.1 Escenario de seguridad

- **Estímulo:** una cuenta intenta consultar los detalles privados o la foto de un hallazgo ajeno, o llamar una operación de encargado sin ese rol.
- **Respuesta esperada:** RLS, Storage o la función RPC rechazan el acceso; la búsqueda devuelve solo un resumen y no comparte las particularidades con OpenAI.
- **Medida de verificación:** probar permisos positivos y negativos con cuentas de usuario y encargado distintas, inspeccionar respuestas y comprobar que el bucket sea privado.
- **Estado:** existen políticas y funciones en las migraciones; falta repetir una matriz completa de pruebas contra la configuración remota antes del piloto.

### 11.2 Escenario de usabilidad

- **Estímulo:** una persona que usa la aplicación por primera vez intenta registrar un objeto y revisar una coincidencia.
- **Respuesta esperada:** puede completar el flujo con formularios y estados en español; si faltan datos obligatorios, recibe una indicación y no se guarda un reporte incompleto.
- **Medida de verificación:** observar a estudiantes usando el flujo, registrar errores o dudas y repetir con lectores de pantalla.
- **Estado:** las pantallas y validaciones están implementadas; no hay una evaluación formal documentada con usuarios.

### 11.3 Escenario de adaptabilidad

- **Estímulo:** el equipo necesita cambiar una regla de coincidencia o agregar un campo al reporte.
- **Respuesta esperada:** el cambio se puede localizar en la capa correspondiente y actualizar sin introducir dependencia directa entre pantallas y servicios remotos.
- **Medida de verificación:** modificar el contrato con migración Room/SQL, mapper, DTO y pruebas; abrir datos existentes sin borrarlos.
- **Estado:** se usan capas, adapters y migraciones versionadas. Cada cambio de contrato todavía requiere coordinar cliente y backend.

### 11.4 Escenario de disponibilidad

- **Estímulo:** se pierde la conexión mientras una persona registra un reporte.
- **Respuesta esperada:** Room conserva el reporte y la pendiente; al volver la conexión, WorkManager puede reintentar sin duplicar la operación confirmada. Las funciones remotas se mantienen identificadas como no disponibles hasta que haya conectividad.
- **Medida de verificación:** desconectar la red durante el guardado, reiniciar la app, reconectar y revisar que se sincronice una sola vez.
- **Estado:** hay persistencia local y pruebas de sincronización; la continuidad del proveedor remoto no tiene SLA declarado.

### 11.5 Escenario de testabilidad

- **Estímulo:** se modifica una regla de validación, persistencia, sincronización o generación de coincidencias.
- **Respuesta esperada:** los componentes aislados pueden probarse sin completar manualmente todo el recorrido en un dispositivo.
- **Medida de verificación:** ejecutar pruebas unitarias de dominio y adapters, pruebas Room/sincronización, pruebas de la Edge Function y compilación/lint Android.
- **Estado:** el repositorio incluye esos tipos de pruebas y la documentación de implementación registra una verificación anterior satisfactoria. Para validar una nueva versión también se necesita el recorrido manual completo con dos cuentas y un encargado.
