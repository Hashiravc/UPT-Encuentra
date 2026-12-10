# SRS — Especificación de requerimientos de software

**Producto:** UPT Encuentra
**Versión del documento:** 2.0


## Índice general

- [INTRODUCCIÓN](#introducción)
- [I. Generalidades de la empresa](#i-generalidades-de-la-empresa)
- [II. Visionamiento de la empresa](#ii-visionamiento-de-la-empresa)
- [III. Análisis de procesos](#iii-análisis-de-procesos)
- [IV. Especificación de requerimientos de software](#iv-especificación-de-requerimientos-de-software)
- [V. Fase de desarrollo](#v-fase-de-desarrollo)
  - [1. Perfiles de usuario](#1-perfiles-de-usuario)
  - [2. Modelo conceptual](#2-modelo-conceptual)
  - [3. Modelo lógico](#3-modelo-lógico)
- [CONCLUSIONES](#conclusiones)
- [RECOMENDACIONES](#recomendaciones)
- [BIBLIOGRAFÍA](#bibliografía)
- [WEBGRAFÍA](#webgrafía)

## INTRODUCCIÓN

Este documento describe los requerimientos del sistema móvil UPT Encuentra y los modelos que ayudan a explicar cómo se usa. La solución permite registrar objetos perdidos y encontrados, conservar reportes en el dispositivo, sugerir coincidencias y llevar una solicitud hasta la revisión presencial de un encargado.

La aplicación Android está desarrollada con Kotlin y Jetpack Compose. Room mantiene los datos locales y WorkManager programa la sincronización. Los servicios remotos utilizan Supabase Auth, PostgreSQL, funciones RPC y Storage privado. Para cuentas conectadas, las sugerencias semánticas se generan mediante una Edge Function de Supabase que utiliza OpenAI Embeddings y pgvector. En el modo de demostración se usa comparación local; no es la misma búsqueda semántica.

El sistema no determina automáticamente quién es propietario de un objeto. Una coincidencia es solo una sugerencia y la devolución requiere validación presencial por una persona autorizada. El documento evita presentar como resultados institucionales datos que no están disponibles en el repositorio, como encuestas de usuarios, un organigrama oficial del servicio o un acuerdo de operación de la UPT.

## I. Generalidades de la empresa

### 1. Nombre de la empresa

La institución que da contexto al proyecto es la **Universidad Privada de Tacna (UPT)**. El nombre del producto de software es **UPT Encuentra**. La aplicación no representa por sí sola una unidad administrativa ni una empresa constituida.

### 2. Visión

**Visión propuesta para el producto:** ser una herramienta digital sencilla que ayude a la comunidad universitaria a comunicar pérdidas y hallazgos, y a coordinar de forma responsable la devolución de objetos.

Esta formulación es una propuesta académica del proyecto; no reemplaza ni cita la visión institucional oficial de la UPT.

### 3. Misión

**Misión propuesta para el producto:** facilitar el registro y seguimiento de objetos perdidos y encontrados, manteniendo protegida la información privada y dejando la validación final de una reclamación a un encargado.

### 4. Organigrama

No se encontró en el repositorio un organigrama oficial de la UPT asociado al servicio de objetos perdidos. El siguiente esquema muestra una organización **propuesta para operar un eventual piloto**, no una estructura institucional aprobada.

```mermaid
flowchart TD
    UPT["Universidad Privada de Tacna"]
    UPT --> AREA["Área responsable por designar"]
    AREA --> ADMIN["Administrador del servicio y de roles"]
    AREA --> STAFF["Encargados de recepción y entrega"]
    COMMUNITY["Comunidad universitaria"] --> USERS["Usuarios de la aplicación"]
    ADMIN --> APP["UPT Encuentra"]
    STAFF --> APP
    USERS --> APP
```

La asignación y revocación del rol `encargado` se realiza desde la administración del backend, no desde el registro normal de usuarios.

## II. Visionamiento de la empresa

### 1. Descripción del problema

Cuando una persona pierde un objeto en el campus, puede no saber si alguien lo encontró, a qué área lo llevó ni con quién coordinar. Si los avisos se hacen por medios distintos, resulta difícil relacionar una pérdida con un hallazgo y mantener un seguimiento.

UPT Encuentra propone reunir reportes, sugerencias de candidatos y solicitudes de recuperación en una aplicación. La app apoya la coordinación, pero no sustituye un procedimiento de custodia de la universidad ni certifica que un reclamante sea el propietario.

La descripción anterior representa el problema de diseño del proyecto. No se encontró una investigación de campo formal que mida su frecuencia o el tiempo que toma el proceso actual.

### 2. Objetivos de negocio

Los siguientes son objetivos propuestos para el servicio, no resultados medidos:

1. Reunir en un canal común los reportes de objetos perdidos y encontrados.
2. Facilitar que las personas revisen candidatos compatibles sin publicar todas las señales particulares de un hallazgo.
3. Dar seguimiento a las solicitudes de recuperación y a su estado.
4. Apoyar a los encargados para registrar recepción, revisión y entrega.
5. Reducir la dependencia de avisos aislados y coordinación informal.

### 3. Objetivos de diseño

- Construir una aplicación nativa para Android 8.0 (API 26) o superior.
- Separar interfaz, lógica de dominio, persistencia local y acceso remoto mediante MVVM y repositorios.
- Permitir guardar reportes localmente y sincronizarlos cuando exista conectividad.
- Autorizar operaciones sensibles en el backend, además de validarlas en la interfaz.
- Mantener privadas las fotos y características particulares del hallazgo.
- Proporcionar sugerencias de candidatos; no automatizar la decisión de propiedad.
- Mantener migraciones y pruebas para los cambios de persistencia.

### 4. Alcance del proyecto

**Incluido en la implementación:**

- registro, inicio y cierre de sesión por correo y contraseña;
- acceso a un espacio local de demostración y asociación confirmada de esos reportes a una cuenta;
- formularios para reportes perdidos y encontrados;
- lista y detalle de reportes propios, cancelación de reportes activos y persistencia local;
- cola de sincronización con WorkManager;
- almacenamiento privado de fotos de hallazgos;
- búsqueda semántica remota con OpenAI Embeddings y pgvector, y comparación determinista en demostración;
- solicitudes privadas de recuperación y consulta de sus estados;
- pantalla de encargado para recepción y resolución de solicitudes;
- revisiones periódicas locales y notificaciones sujetas a permisos.

**Fuera del alcance actual:** aplicación web o iOS, GPS/mapa, chat, notificaciones push, reconocimiento de imágenes, recuperación de contraseña, autenticación Google y prueba automatizada de identidad o propiedad.

### 5. Viabilidad del sistema

| Aspecto | Evaluación |
|---|---|
| Técnica | El MVP es viable: existen cliente Android, persistencia local, sincronización, backend y pruebas en el repositorio. La búsqueda semántica depende de Supabase, OpenAI y la configuración correcta de ambos. |
| Operativa | Condicionada. Para uso institucional se debe designar un área responsable, definir dónde se reciben objetos y quién puede aprobar o registrar entregas. |
| Económica | No cuantificada. Los costos dependen del plan de Supabase, almacenamiento/fotos, uso de embeddings, mantenimiento y operación del personal. Se requieren métricas de un piloto para estimarlos. |
| Legal y privacidad | Pendiente de revisión institucional. Deben definirse información al usuario, retención, eliminación, responsable de los datos y respuesta a incidentes conforme a las normas aplicables. |

El resultado actual es adecuado para demostración y evaluación académica. No se considera una aprobación de producción ni un compromiso de disponibilidad.

### 6. Información obtenida del levantamiento de información

Para ajustar este SRS se revisaron el código Android, las rutas de navegación, la configuración de Room, los repositorios, las migraciones y funciones de Supabase, además de la documentación del proyecto: README, factibilidad, diccionario de datos, coincidencias y pruebas.

De esa revisión se confirmó que:

- Room está en versión 4 y conserva reportes, pendientes, coincidencias y solicitudes;
- los reportes se sincronizan por cuenta mediante WorkManager;
- la búsqueda conectada usa una Edge Function con OpenAI y pgvector;
- en demostración se usa un motor local de comparación;
- el encargado registra recepción y resolución, y la validación debe ser presencial;
- la aplicación implementa alertas locales periódicas, no notificaciones push.

No se encontraron entrevistas, encuestas, observación formal del proceso institucional ni actas de aprobación. Por eso no se atribuyen opiniones o cifras a estudiantes, trabajadores o autoridades. El proceso actual de la siguiente sección se presenta como una representación conceptual del problema, no como un resultado estadístico del levantamiento.

## III. Análisis de procesos

### a) Diagrama del proceso actual — Diagrama de actividades

La secuencia representa la situación informal tomada como punto de partida del proyecto. Los avisos y consultas pueden realizarse por canales diferentes; el diagrama no afirma que exista un único procedimiento oficial para toda la universidad.

```mermaid
flowchart TD
    LOST["Persona pierde un objeto"] --> NOTICE["Busca o comunica la pérdida"]
    FOUND["Otra persona encuentra un objeto"] --> INFORM["Comunica el hallazgo o lo conserva"]
    NOTICE --> CROSS{"¿La información llega a quien encontró el objeto?"}
    INFORM --> CROSS
    CROSS -->|"No"| NOFOLLOW["No se establece seguimiento común"]
    CROSS -->|"Sí"| COORD["Coordinar una revisión manual"]
    COORD --> CHECK["Comparar el objeto con lo descrito"]
    CHECK --> RETURN["Si se identifica, coordinar devolución"]
```

### b) Diagrama del proceso propuesto — Diagrama de actividades inicial

La propuesta guarda reportes en el dispositivo y sincroniza los pendientes al recuperar conexión. Las sugerencias ayudan a encontrar casos que revisar; la custodia y la entrega siguen a cargo de un encargado.

```mermaid
flowchart TD
    USER["Usuario"] --> TYPE{"¿Perdió o encontró un objeto?"}
    TYPE -->|"Perdió"| LOST["Completa reporte PERDIDO"]
    TYPE -->|"Encontró"| FOUND["Completa reporte ENCONTRADO y adjunta foto"]
    LOST --> VALID["Validar datos y característica particular"]
    FOUND --> VALID
    VALID --> LOCAL["Guardar reporte y pendiente en Room"]
    LOCAL --> NET{"¿Hay conexión y sesión válida?"}
    NET -->|"No"| WAIT["Conservar reporte local"]
    WAIT --> NET
    NET -->|"Sí"| SYNC["WorkManager sincroniza reporte y foto"]
    SYNC --> SEARCH{"¿El usuario busca candidatos?"}
    SEARCH -->|"No"| MYREPORTS["Consultar reportes propios"]
    SEARCH -->|"Sí"| MATCH["Buscar coincidencias y mostrar resúmenes"]
    MATCH --> CLAIM["Enviar explicación privada"]
    CLAIM --> STAFF["Encargado recibe y revisa el hallazgo"]
    STAFF --> VERIFY["Verificación presencial"]
    VERIFY --> DECIDE{"¿Corresponde entregar el objeto?"}
    DECIDE -->|"No"| REJECT["Rechazar o mantener solicitud según el caso"]
    DECIDE -->|"Sí"| DELIVER["Registrar entrega y actualizar estados"]
```

## IV. Especificación de requerimientos de software

### a) Cuadro de requerimientos funcionales inicial

Esta tabla resume la línea base funcional del proyecto. Es una reconstrucción del objetivo inicial descrito por la documentación disponible, no una transcripción de entrevistas.

| ID inicial | Requerimiento funcional inicial |
|---|---|
| RFI-01 | El sistema permitirá registrar e iniciar sesión con una cuenta. |
| RFI-02 | El usuario podrá registrar objetos perdidos y encontrados. |
| RFI-03 | El usuario podrá consultar sus reportes. |
| RFI-04 | El sistema sugerirá posibles relaciones entre pérdidas y hallazgos. |
| RFI-05 | El usuario podrá solicitar la recuperación de un candidato. |
| RFI-06 | Un responsable podrá revisar una solicitud y registrar una devolución. |
| RFI-07 | La información se conservará para permitir consultar los reportes y continuar el proceso. |

### b) Cuadro de requerimientos no funcionales

| ID | Requerimiento no funcional | Verificación o limitación actual |
|---|---|---|
| RNF-01 Seguridad | Restringir información y acciones por cuenta y rol. | Auth, RLS y operaciones RPC; se debe comprobar la configuración efectiva del proyecto remoto. |
| RNF-02 Privacidad | No exponer detalles particulares ni foto del candidato a quien busca. | La búsqueda devuelve un resumen; los detalles no se envían a OpenAI. |
| RNF-03 Continuidad local | Conservar reportes pendientes sin conexión y reintentar luego. | Room y WorkManager implementados; ciertas acciones remotas siguen requiriendo internet. |
| RNF-04 Consistencia | No mezclar datos de cuentas ni confirmar versiones incorrectas. | El flujo de sincronización valida cuenta, ID y versión. |
| RNF-05 Compatibilidad | Funcionar en Android API 26 o superior. | Configurado como `minSdk = 26`; falta una matriz amplia de dispositivos físicos. |
| RNF-06 Mantenibilidad | Separar interfaz, dominio, datos y comunicación remota. | MVVM, repositorios, adapters, Hilt y migraciones versionadas. |
| RNF-07 Usabilidad | Facilitar el registro y seguimiento en español desde una pantalla móvil. | Implementado; no hay evaluación formal con usuarios documentada. |
| RNF-08 Rendimiento | Limitar candidatos y reutilizar embeddings si no cambia el texto indexado. | Se limita la búsqueda; no hay mediciones de latencia o carga real. |
| RNF-09 Disponibilidad | Permitir que algunas operaciones locales continúen ante pérdida de red. | No hay SLA; autenticación inicial, búsqueda remota y operaciones de encargado dependen de conectividad. |
| RNF-10 Accesibilidad | Permitir uso con ajustes de texto y herramientas de accesibilidad Android. | Requiere pruebas específicas con TalkBack y usuarios. |
| RNF-11 Observabilidad | Informar estados de sincronización y no descartar silenciosamente pendientes. | El sincronizador diferencia espera, sincronizando, actualizado, sin conexión, sesión vencida y error. |
| RNF-12 Integridad de fotos | Restringir formato, tamaño y ruta de las imágenes. | JPEG, máximo 5 MiB y ruta comprobada en el flujo remoto. |

### c) Cuadro de requerimientos funcionales final

Los requerimientos siguientes reflejan las funciones y restricciones encontradas en el repositorio.

| ID final | Requerimiento funcional | Estado |
|---|---|---|
| RFF-01 | Registrar una cuenta, iniciar sesión, renovar sesión y cerrar sesión usando correo y contraseña. | Implementado con Supabase Auth. |
| RFF-02 | Entrar a un espacio de demostración local independiente de la cuenta remota. | Implementado; no sincroniza automáticamente. |
| RFF-03 | Asociar reportes de demostración a una cuenta solo después de confirmación explícita. | Implementado. |
| RFF-04 | Crear reportes perdidos y encontrados con descripción, categoría, fecha, zona, referencia, atributos generales y al menos una particularidad. | Implementado con validación en cliente y servidor. |
| RFF-05 | Exigir foto JPEG y área de entrega para un hallazgo; guardar la imagen en Storage privado. | Implementado; tamaño remoto máximo de 5 MiB. |
| RFF-06 | Consultar la lista y el detalle de reportes del espacio o cuenta activa. | Implementado con Room y sincronización. |
| RFF-07 | Cancelar un reporte activo propio sin modificar las características publicadas. | Implementado con control de estado y versión. |
| RFF-08 | Guardar reportes y solicitudes localmente y mantener pendientes por cuenta hasta completar sincronización. | Implementado con Room y WorkManager. |
| RFF-09 | Buscar coincidencias semánticas para una pérdida propia activa y conectada. | Implementado con Edge Function, OpenAI Embeddings y pgvector. |
| RFF-10 | Usar coincidencias locales deterministas en el modo demostración. | Implementado; no equivale a la búsqueda remota. |
| RFF-11 | Mostrar como máximo cinco resúmenes y no revelar al reclamante la foto ni las características particulares del hallazgo. | Implementado en el contrato de búsqueda. |
| RFF-12 | Permitir enviar una explicación privada de 10 a 1000 caracteres y consultar las solicitudes propias. | Implementado; el envío puede quedar pendiente mientras no haya conexión. |
| RFF-13 | Permitir a un encargado consultar hallazgos y solicitudes, registrar recepción y resolver solicitudes. | Implementado; rol y estados se validan en el servidor. |
| RFF-14 | Registrar una entrega, actualizar los reportes y cerrar solicitudes incompatibles en el backend. | Implementado; requiere verificación presencial y conexión. |
| RFF-15 | Habilitar revisiones periódicas locales y notificaciones de coincidencias si el usuario las activa y concede permisos. | Implementado como alerta local, no push. |

### d) Reglas de negocio

1. El usuario normal no puede asignarse a sí mismo el rol `encargado`; ese rol se administra en el backend.
2. Cada reporte tiene ID estable y versión positiva. Los datos publicados no se editan libremente; se permite cancelar un reporte activo propio.
3. Categoría, descripción, fecha, zona y referencia se validan antes de guardar. La fecha del evento no puede ser futura.
4. Se requiere por lo menos una señal, accesorio o inscripción, cada una de hasta 160 caracteres.
5. Categoría y atributos generales tienen límites definidos por la validación de la aplicación; marca, modelo y color son opcionales.
6. Un reporte `ENCONTRADO` requiere área de entrega y fotografía. La foto remota debe ser JPEG y no superar 5 MiB.
7. El acceso a reportes y solicitudes se filtra por cuenta; una operación remota valida la sesión y autorización en el servidor.
8. Una búsqueda real solo se permite para una pérdida propia activa y usa hallazgos de otras personas compatibles por categoría, fecha y atributos generales.
9. La búsqueda semántica utiliza texto público (descripción, marca, modelo y color), vector de 512 dimensiones con `text-embedding-3-small`, distancia coseno y umbral configurado de 0.78. Se consultan hasta 40 candidatos compatibles y se devuelven hasta cinco sugerencias.
10. El puntaje organiza candidatos y no expresa probabilidad de propiedad. Una coincidencia no aprueba una reclamación.
11. Los detalles particulares y las fotos no se envían al servicio de embeddings ni se exponen en la respuesta de coincidencias.
12. Si la función semántica presenta ciertos errores temporales configurados, la app puede intentar la comparación anterior; los errores de autorización no deben mostrarse como éxito.
13. Una explicación de recuperación debe tener entre 10 y 1000 caracteres. El servidor aplica restricciones para evitar solicitudes incompatibles o duplicadas.
14. Solo un encargado puede registrar recepción y resolver solicitudes. La aprobación requiere custodia y verificación presencial; marcar entregada requiere una nueva confirmación.
15. La entrega actualiza reportes relacionados, crea el registro de entrega y cierra solicitudes incompatibles en el servidor.
16. La búsqueda real, recepción y entrega requieren internet. Los pendientes locales no se descartan por una falla de red.

## V. Fase de desarrollo

### 1. Perfiles de usuario

| Perfil | Necesidad | Acciones disponibles | Restricciones |
|---|---|---|---|
| Usuario de la comunidad | Informar una pérdida o hallazgo y conocer el seguimiento. | Crear cuenta, publicar/consultar reportes, buscar candidatos, enviar solicitud y revisar estados. | Solo consulta los datos autorizados de su cuenta; no decide sobre reclamaciones. |
| Usuario en demostración | Probar el recorrido sin conectarse a una cuenta real. | Crear reportes locales, observarlos y probar comparación local. | Sus datos no se publican automáticamente; la búsqueda semántica remota no está disponible en este espacio. |
| Encargado | Atender los objetos que se reciben y las reclamaciones. | Consultar hallazgos y solicitudes, registrar recepción y resolver solicitudes. | Requiere rol asignado por administración, conexión y verificación presencial. |
| Administrador del backend | Mantener el proyecto y asignar permisos de operación. | Configurar Supabase, migraciones y rol encargado. | No es una función administrativa dentro de la app móvil. |

### 2. Modelo conceptual

#### a) Diagrama de paquetes

El cliente Android separa interfaz y navegación, lógica de dominio, persistencia y comunicación remota. Las carpetas `supabase/` y `server/` contienen los componentes de backend y apoyo a pruebas.

```mermaid
flowchart TB
    subgraph Android["app/src/main/java/com/example/uptencuentra"]
        UI["ui: screens, components, viewmodel"]
        NAV["navigation"]
        DOMAIN["domain: model, repository, validation, service"]
        DATA["data: repository, model, api"]
        LOCAL["data/local: Room, DAO, migraciones"]
        SYNC["data/sync"]
        AUTH["data/auth"]
        PHOTOS["data/photos"]
        NOTIFY["data/notifications"]
        DI["di"]
        UI --> NAV
        UI --> DOMAIN
        UI --> DATA
        DATA --> DOMAIN
        DATA --> LOCAL
        DATA --> SYNC
        DATA --> AUTH
        DATA --> PHOTOS
        SYNC --> LOCAL
        DI -. configura .-> DATA
    end
    SUPABASE["supabase/migrations y functions"]
    SCRIPTS["server: pruebas y evaluación"]
    DATA --> SUPABASE
    SUPABASE --> SCRIPTS
```

#### b) Diagrama de casos de uso

El diagrama contiene los once casos del SAD. La sincronización automática forma parte de publicar reportes, asociar datos y enviar solicitudes.

```mermaid
flowchart LR
    USER["Usuario"] --> UC01(["CU-01 Crear cuenta"])
    USER --> UC02(["CU-02 Iniciar o cerrar sesión"])
    USER --> UC03(["CU-03 Entrar a demostración"])
    USER --> UC04(["CU-04 Asociar reportes de demostración"])
    USER --> UC05(["CU-05 Publicar reporte"])
    USER --> UC06(["CU-06 Consultar y gestionar reportes"])
    USER --> UC07(["CU-07 Buscar coincidencias"])
    USER --> UC08(["CU-08 Configurar alertas locales"])
    USER --> UC09(["CU-09 Solicitar recuperación"])
    USER --> UC10(["CU-10 Consultar solicitudes"])
    STAFF["Encargado"] --> UC11(["CU-11 Recibir y resolver devolución"])
    subgraph SYSTEM["UPT Encuentra"]
        UC01
        UC02
        UC03
        UC04
        UC05
        UC06
        UC07
        UC08
        UC09
        UC10
        UC11
    end
```

#### c) Escenarios de casos de uso (narrativa)

**CU-01 — Crear cuenta.** La persona ingresa nombre, correo y contraseña, repite la contraseña y envía el formulario. La app valida los campos y solicita el registro a Supabase Auth. Si Auth devuelve una sesión, se abre el inicio; si falla, la app muestra un error. El registro requiere conexión.

**CU-02 — Iniciar o cerrar sesión.** Un usuario registrado ingresa con su correo y contraseña. La app abre el espacio de la cuenta y programa sincronización; al cerrar sesión se detienen los trabajos asociados y se limpian avisos. Un problema de sesión no elimina los reportes locales.

**CU-03 — Entrar a demostración.** Desde la pantalla de acceso, la persona elige entrar sin internet. La aplicación abre un espacio local separado y utiliza reglas locales para las coincidencias. Los datos no se envían a Supabase automáticamente.

**CU-04 — Asociar reportes de demostración.** Un usuario autenticado con reportes locales confirma que desea asociarlos a su cuenta. Al confirmar, la app los encola para sincronización; cancelar el diálogo no cambia esos reportes ni los envía.

**CU-05 — Publicar reporte.** El usuario selecciona perdido o encontrado y completa los campos. La app valida fecha y características particulares; para hallazgos también exige foto y área de entrega. Guarda el reporte en Room y programa WorkManager cuando corresponde. Sin red, el reporte de cuenta queda pendiente.

**CU-06 — Consultar y gestionar reportes.** El usuario abre la lista filtrada por su cuenta y selecciona un reporte para ver sus datos. Si el reporte sigue activo, puede cancelarlo; no puede cambiar libremente las características ya publicadas ni cancelar datos de otra cuenta.

**CU-07 — Buscar coincidencias.** El dueño de una pérdida activa solicita candidatos. En una cuenta conectada, el backend valida la propiedad, filtra reportes encontrados y compara embeddings con pgvector. La app muestra hasta cinco resúmenes; si está en modo demostración usa la comparación local. Una falla temporal de la función IA puede activar el comparador anterior, pero un error de permisos se informa.

**CU-08 — Configurar alertas locales.** El usuario activa o desactiva las revisiones periódicas desde la pantalla de inicio. Si Android lo solicita, debe conceder permiso de notificaciones. Las revisiones son locales y no garantizan una ejecución a una hora exacta.

**CU-09 — Solicitar recuperación.** El usuario escoge una coincidencia, escribe una explicación privada entre 10 y 1000 caracteres y guarda la solicitud. Para una cuenta real se programa el envío; en demostración queda local. El backend puede rechazar una solicitud duplicada o un candidato que cambió de estado.

**CU-10 — Consultar solicitudes.** El solicitante abre “Mis solicitudes” y observa el estado local más reciente. Sin conexión, ese estado puede estar desactualizado hasta la próxima sincronización.

**CU-11 — Recibir y resolver devolución.** El encargado autorizado consulta hallazgos y solicitudes, registra la recepción y el área, revisa el caso presencialmente y resuelve la solicitud. Para marcar la entrega confirma la verificación; el backend actualiza reportes y cierra solicitudes incompatibles. Sin rol o sin conexión, la operación no se completa.

### 3. Modelo lógico

#### a) Análisis de objetos

| Objeto | Descripción y relaciones principales |
|---|---|
| `UsuarioSesion` | Identidad activa; contiene el ID, correo y condición de encargado/demostración. |
| `Reporte` | Pérdida o hallazgo con estado y versión; pertenece a una cuenta. Puede tener ubicación, características generales y particulares. |
| `UbicacionReporte` | Zona y referencia textual del lugar reportado; no es una coordenada GPS. |
| `CaracteristicasObjeto` | Marca, modelo y color, usados como datos generales. |
| `CaracteristicasParticulares` | Señal, accesorios e inscripción; información con acceso más restringido. |
| `PendienteEntity` | Instantánea de una operación por enviar; se asocia a ID, versión y cuenta del reporte. |
| `Coincidencia` | Resumen de un candidato relacionado con una pérdida. Su puntaje no confirma propiedad. |
| `SolicitudRecuperacion` | Explicación privada y estado de una reclamación. |
| `Custodia` | Registro de recepción del hallazgo por parte de un encargado. |
| `Entrega` | Registro de la operación final, encargado, destinatario y solicitud resuelta. |
| `Foto` | Archivo JPEG local o ruta de un objeto en Storage privado. |
| `Embeddings` | Vectores internos de PostgreSQL para la búsqueda semántica; no se muestran como datos de usuario. |

Los objetos de persistencia local más relevantes son `ReporteEntity`, `PendienteEntity`, `CoincidenciaEntity` y `SolicitudEntity`. En el backend se usan tablas y funciones de PostgreSQL descritas con más detalle en el [diccionario de datos](Diccionario_datos.md).

#### b) Diagrama de actividades con objetos

El flujo muestra cómo cambia el reporte y cómo se asocian los objetos de datos a medida que se publica, sincroniza y reclama un hallazgo.

```mermaid
flowchart TD
    START(("Inicio")) --> FORM["Usuario completa formulario"]
    FORM --> VALID{"¿Datos válidos?"}
    VALID -->|"No"| ERR["Mostrar validaciones"]
    ERR --> FORM
    VALID -->|"Sí"| DRAFT["Objeto Reporte: borrador validado"]
    DRAFT --> TX["Room: guardar ReporteEntity y PendienteEntity"]
    TX --> LOCAL["Objeto Reporte: local / pendiente"]
    LOCAL --> NET{"¿Cuenta conectada y hay red?"}
    NET -->|"No"| ENDLOCAL["Reporte disponible localmente"]
    NET -->|"Sí"| SYNC["WorkManager sincroniza reporte y foto"]
    SYNC --> SERVER["PostgreSQL: reporte confirmado"]
    SERVER --> SEARCH{"¿El usuario busca candidatos?"}
    SEARCH -->|"No"| ENDREMOTE(("Fin"))
    SEARCH -->|"Sí"| MATCH["Crear o recuperar embeddings y comparar candidatos"]
    MATCH --> SUMMARY["Objeto Coincidencia: guardar resumen en Room"]
    SUMMARY --> CLAIM["Usuario crea SolicitudRecuperacion"]
    CLAIM --> STAFF["Encargado registra Custodia y revisa el caso"]
    STAFF --> VERIFY{"¿Verificación presencial aprobada?"}
    VERIFY -->|"No"| REJECT["Registrar rechazo o mantener estado válido"]
    VERIFY -->|"Sí"| DELIVERY["Crear Entrega y actualizar estados"]
    REJECT --> ENDREMOTE
    DELIVERY --> ENDREMOTE
```

#### c) Diagrama de secuencia

Este escenario conecta la búsqueda, la solicitud y la intervención del encargado. Los datos privados del hallazgo permanecen en el servidor y no forman parte del resumen que ve el solicitante.

```mermaid
sequenceDiagram
    actor U as Usuario
    participant UI as Compose y ViewModel
    participant R as RecuperacionRepository
    participant ROOM as Room
    participant EDGE as Edge Function
    participant DB as PostgreSQL y pgvector
    participant OAI as OpenAI Embeddings
    actor E as Encargado

    U->>UI: Buscar candidatos para pérdida activa
    UI->>R: buscar(perdidaId)
    R->>EDGE: buscarCoincidencias(token, perdidaId)
    EDGE->>DB: Validar dueño, estado y candidatos compatibles
    DB-->>EDGE: Hasta 40 hallazgos elegibles
    EDGE->>OAI: Generar embeddings del texto público faltante
    OAI-->>EDGE: Vectores de 512 dimensiones
    EDGE->>DB: Comparar vectores y filtrar por umbral
    DB-->>EDGE: Hasta cinco resúmenes
    EDGE-->>R: categoría, zona, fecha, puntaje y motivos
    R->>ROOM: Guardar coincidencias
    ROOM-->>UI: Emitir resultados
    UI-->>U: Mostrar sugerencias

    U->>UI: Enviar explicación
    UI->>R: solicitar(coincidencia, explicación)
    R->>ROOM: Guardar solicitud local
    R->>DB: Enviar solicitud cuando hay conexión
    DB-->>R: Estado de solicitud
    E->>DB: Registrar recepción y resolver tras validar presencialmente
    DB-->>R: Estados y entrega actualizados
    R->>ROOM: Sincronizar cambios
    ROOM-->>UI: Emitir estado actualizado
```

#### d) Diagrama de clases

El siguiente diagrama representa las clases centrales del cliente y sus relaciones de uso. No enumera todos los DTO ni cada entidad generada por Room.

```mermaid
classDiagram
    class UsuarioSesion {
        +String id
        +String correo
        +Boolean esEncargado
        +Boolean esDemostracion
    }
    class Reporte {
        +String id
        +TipoReporte tipo
        +String categoria
        +EstadoReporte estado
        +Int version
        +cancelar()
    }
    class UbicacionReporte
    class CaracteristicasObjeto
    class CaracteristicasParticulares
    class Coincidencia {
        +String id
        +String perdidaId
        +Int puntaje
        +List motivos
    }
    class SolicitudRecuperacion {
        +String id
        +String coincidenciaId
        +String explicacion
        +String estado
    }
    class ReporteRepository {
        <<interface>>
        +observarReportes()
        +observarReporte(id)
        +guardar(reporte)
        +cancelar(id)
    }
    class OfflineFirstReporteRepository
    class RecuperacionRepository
    class AppDatabase
    class ReporteDao
    class PendienteDao
    class SupabaseApi

    Reporte *-- UbicacionReporte
    Reporte *-- CaracteristicasObjeto
    Reporte *-- CaracteristicasParticulares
    UsuarioSesion --> Reporte : cuenta activa
    Reporte --> Coincidencia : pérdida consultada
    Coincidencia --> SolicitudRecuperacion : origina
    ReporteRepository <|.. OfflineFirstReporteRepository
    OfflineFirstReporteRepository --> AppDatabase
    OfflineFirstReporteRepository --> ReporteDao
    OfflineFirstReporteRepository --> PendienteDao
    RecuperacionRepository --> AppDatabase
    RecuperacionRepository --> SupabaseApi
```

## CONCLUSIONES

- UPT Encuentra implementa las funciones principales de un MVP: acceso, reportes, persistencia local, sincronización, sugerencias y seguimiento de recuperación.
- La arquitectura incluye caminos diferentes para cuenta conectada y demostración local; estos no deben confundirse.
- Las coincidencias semánticas son orientativas. La decisión de devolución necesita validación presencial de un encargado.
- Hay controles de privacidad y autorización en el backend, pero una migración en el repositorio no demuestra por sí sola que todas las políticas remotas estén correctamente desplegadas.
- El repositorio no contiene evidencia de levantamiento formal con la comunidad ni aprobación institucional para operar como servicio de producción.

## RECOMENDACIONES

1. Confirmar con la UPT el área responsable, el protocolo de custodia, horarios y responsables de asignar el rol encargado.
2. Revisar las políticas RLS, Storage, funciones RPC y configuración del proyecto Supabase en un entorno controlado.
3. Definir información de privacidad, retención, eliminación y atención de incidentes con las áreas institucionales correspondientes.
4. Completar pruebas manuales de extremo a extremo con dos cuentas reales y una cuenta encargada, además de las pruebas automatizadas.
5. Probar accesibilidad y facilidad de uso con estudiantes y personal, incluyendo TalkBack y tamaños de texto ampliados.
6. Medir volumen de reportes, tamaño de fotos, latencia y costo de servicios durante un piloto antes de estimar producción.
7. Evaluar la calidad de las sugerencias con casos variados anonimizados; ajustar umbrales sin tratar el puntaje como prueba de propiedad.

## BIBLIOGRAFÍA

- Equipo UPT Encuentra. *Documento de arquitectura de software (SAD)*. `docs/Informe_SAD.md`.
- Equipo UPT Encuentra. *Diccionario de datos — UPT Encuentra*. `docs/Diccionario_datos.md`.
- Equipo UPT Encuentra. *Funcionamiento y prueba implementados*. `docs/IMPLEMENTACION_Y_PRUEBA.md`.
- Equipo UPT Encuentra. *Coincidencias con OpenAI y pgvector*. `docs/COINCIDENCIAS_IA.md`.
- Equipo UPT Encuentra. *Estudio de factibilidad — UPT Encuentra*. `docs/Factibilidad.md`.
- Repositorio del proyecto. Código Android, migraciones y funciones de Supabase.

## WEBGRAFÍA

- Android Developers. *Jetpack Compose*. https://developer.android.com/develop/ui/compose
- Android Developers. *Room persistence library*. https://developer.android.com/training/data-storage/room
- Android Developers. *WorkManager*. https://developer.android.com/develop/background-work/background-tasks/persistent
- Supabase. *Documentación oficial*. https://supabase.com/docs
- OpenAI. *Embeddings*. https://platform.openai.com/docs/guides/embeddings
- pgvector. *Extensión de vectores para PostgreSQL*. https://github.com/pgvector/pgvector
