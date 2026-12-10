# INFORME FINAL — UPT ENCUENTRA

**Universidad Privada de Tacna (UPT)**

## Equipo de proyecto

| Integrante | Código |
|---|---|
| Ariana Byanca Sofía Espinoza Castañeda | 2022073904 |
| Hashira Belén Vargas Candia | 2022075480 |
| Richard Podesta | 2022075743 |

**Docente:** ING. ALBERTO JOHNATAN FLORES RODRIGUEZ

---

# ÍNDICE GENERAL

1. [Antecedentes](#1-antecedentes)
   1. [Contexto global](#11-contexto-global)
   2. [Problemática general](#12-problemática-general)
   3. [Solución propuesta](#13-solución-propuesta)
2. [Planteamiento del problema](#2-planteamiento-del-problema)
   1. [Problema central](#21-problema-central)
   2. [Justificación](#22-justificación)
   3. [Alcance](#23-alcance)
3. [Objetivos](#3-objetivos)
4. [Marco teórico](#4-marco-teórico)
5. [Desarrollo de la solución](#5-desarrollo-de-la-solución)
   1. [Análisis de factibilidad](#51-análisis-de-factibilidad)
   2. [Tecnología de desarrollo](#52-tecnología-de-desarrollo)
   3. [Metodología de implementación](#53-metodología-de-implementación)
6. [Cronograma](#6-cronograma)
7. [Presupuesto](#7-presupuesto)
8. [Conclusiones](#8-conclusiones)
9. [Recomendaciones](#9-recomendaciones)
10. [Bibliografía](#10-bibliografía)
11. [Anexos](#11-anexos)
   1. [Informe de factibilidad](#anexo-01-informe-de-factibilidad)
   2. [Documento de visión](#anexo-02-documento-de-visión)
   3. [Especificación de requisitos de software](#anexo-03-especificación-de-requisitos-de-software-srs)
   4. [Documento de arquitectura de software](#anexo-04-documento-de-arquitectura-de-software-sad)
   5. [Manuales y otros documentos](#anexo-05-manuales-y-otros-documentos)

---

# 1. Antecedentes

## 1.1 Contexto global

La pérdida de objetos es una situación frecuente en campus universitarios y espacios públicos. La información que identifica dónde ocurrió un hallazgo, cuándo se produjo y qué características particulares tiene el objeto suele circular por avisos informales, grupos de mensajería o publicaciones aisladas.

La disponibilidad de teléfonos inteligentes permite desarrollar aplicaciones móviles que registren esta información, conserven datos incluso sin conexión y comuniquen un seguimiento posterior. Las soluciones actuales deben combinar buena experiencia de usuario con controles de privacidad, autenticación y administración de permisos.

UPT Encuentra es un proyecto académico desarrollado para el entorno Android y orientado a la Universidad Privada de Tacna. Su alcance fue reconstruido a partir del código y la documentación presentes en el repositorio; no representa una declaración oficial ni una implementación aprobada por la UPT.

## 1.2 Problemática general

Cuando una persona pierde un objeto dentro de la universidad puede desconocer si otra persona lo encontró, dónde fue recibido o con qué área debe coordinar la devolución. Además, publicar todas las características particulares puede facilitar reclamos falsos o revelar información innecesaria.

El proceso informal presenta los siguientes problemas:

- la información está distribuida en canales diferentes;
- no existe necesariamente un seguimiento común de reportes y solicitudes;
- no es sencillo distinguir candidatos relacionados de objetos visualmente similares;
- las pruebas privadas pueden perderse o exponerse durante la coordinación;
- el registro manual no garantiza trazabilidad de recepción y entrega.

El proyecto no certifica propiedad. Una coincidencia es una sugerencia que debe confirmarse mediante revisión presencial por una persona encargada.

## 1.3 Solución propuesta

UPT Encuentra propone una aplicación móvil que permite:

1. registrar objetos perdidos y encontrados;
2. adjuntar una foto privada a los hallazgos;
3. conservar reportes localmente cuando no existe internet;
4. sincronizar reportes pendientes con Supabase;
5. encontrar candidatos compatibles mediante reglas locales o búsqueda semántica remota;
6. enviar explicaciones privadas de propiedad;
7. registrar la recepción del objeto y su entrega por personal autorizado.

El recorrido principal es: **reportar → buscar coincidencias → verificar → recuperar**.

```mermaid
flowchart LR
    A[Usuario] --> B[Inicia sesión o usa demostración local]
    B --> C[Publica pérdida o hallazgo]
    C --> D[Guarda en Room]
    D --> E[WorkManager sincroniza]
    E --> F[Supabase y Storage privado]
    F --> G[Busca candidato compatible]
    G --> H[Explicación privada]
    H --> I[Encargado recibe y verifica]
    I --> J[Entrega registrada]
```

# 2. Planteamiento del problema

## 2.1 Problema central

¿Cómo diseñar una aplicación móvil que permita centralizar los reportes de objetos perdidos y encontrados en la UPT, sugerir candidatos compatibles sin divulgar las pruebas privadas y registrar una devolución validada por un encargado?

## 2.2 Justificación

El proyecto se justifica porque busca resolver una necesidad de coordinación dentro de un entorno universitario. La aplicación aporta:

- un canal único para publicar y consultar reportes;
- almacenamiento local para continuar el flujo ante pérdida de conectividad;
- separación de datos públicos y características privadas;
- trazabilidad de solicitudes, custodia y entregas;
- una arquitectura móvil mantenible basada en capas y patrones conocidos;
- una base verificable para exposición, pruebas académicas y piloto controlado.

La aplicación no reemplaza el procedimiento institucional de custodia. Su función principal es apoyar la coordinación y dejar constancia del proceso.

## 2.3 Alcance

### Incluido

- registro e inicio de sesión con correo y contraseña mediante Supabase Auth;
- espacio local de demostración separado de la cuenta remota;
- creación y consulta de reportes perdidos y encontrados;
- persistencia local con Room y sincronización con WorkManager;
- cámara, galería, reducción de imágenes y almacenamiento privado;
- coincidencias locales deterministas y coincidencias semánticas remotas;
- solicitudes privadas de recuperación;
- recepción y entrega por cuentas con rol `encargado`;
- alertas locales periódicas sujetas a permisos Android;
- pruebas unitarias, instrumentadas, de migración y de integración documentadas.

### No incluido

- aplicación web o iOS;
- GPS, mapas o geolocalización;
- chat entre usuarios;
- reconocimiento automático de imágenes;
- notificaciones push;
- recuperación de contraseña;
- autenticación institucional Google o otros proveedores;
- prueba automática de identidad o propiedad;
- aceptación institucional formal;
- medición de campo, encuesta o prueba de carga real.

# 3. Objetivos

## Objetivo general

Desarrollar una aplicación móvil Android que facilite el registro, búsqueda y recuperación de objetos perdidos o encontrados en la UPT, manteniendo la información privada y dejando la validación final a un encargado.

## Objetivos específicos

1. Capturar datos públicos y características particulares de objetos perdidos y encontrados.
2. Conservar reportes y pendientes en el dispositivo mediante persistencia local.
3. Sincronizar reportes y fotos cuando exista conexión y una sesión válida.
4. Generar sugerencias de candidatos sin revelar al reclamante las pruebas privadas del hallazgo.
5. Permitir que el usuario solicite recuperación mediante una explicación privada.
6. Proporcionar al encargado herramientas para registrar recepción, revisar solicitudes y confirmar entregas.
7. Separar operaciones públicas, datos sensibles y funciones administrativas mediante autenticación, RLS y RPC.
8. Documentar arquitectura, requisitos, factibilidad, pruebas y límites del producto.

# 4. Marco teórico

## Aplicaciones móviles Android

UPT Encuentra utiliza Kotlin y Jetpack Compose. Android 8.0 se estableció como `minSdk` 26 y el proyecto usa `targetSdk` 37. Compose permite construir la interfaz declarativa; Navigation Compose controla las rutas.

## Arquitectura MVVM

Model–View–ViewModel separa presentación, estado de pantalla y datos. Los ViewModels mantienen el estado con StateFlow, los repositorios coordinan fuentes locales y remotas y la interfaz consume información observable sin conocer SQL ni HTTP directamente.

## Repository y offline first

El patrón Repository abstrae la persistencia y las operaciones remotas. Room funciona como base local y WorkManager ejecuta tareas de sincronización persistentes. Esta estrategia conserva reportes, solicitudes y resultados ante pérdida de conexión.

## Supabase, PostgreSQL y seguridad

Supabase proporciona autenticación, PostgreSQL, Storage y funciones de servidor. Las políticas de Row Level Security restringen las filas según identidad y rol. Las operaciones sensibles se exponen por funciones RPC autorizadas.

Los conceptos principales son:

- **RLS:** control de acceso directo a filas.
- **RPC:** operación remota con validaciones del servidor.
- **Security definer:** ejecución con contexto controlado de una función definida por el proyecto.
- **Bucket privado:** almacenamiento de fotos sin acceso público.

## Coincidencias

El proyecto conserva dos mecanismos:

- **Motor local:** normaliza palabras y calcula una medida determinista de coincidencia con los reportes disponibles en el dispositivo.
- **Motor remoto:** PostgreSQL compara embeddings de texto mediante pgvector y un modelo de OpenAI. La búsqueda utiliza descripción, marca, modelo y color, sin enviar características particulares, autores, correos o fotos.

El puntaje semántico inicial fue configurado en 0.78 y se limita a los candidatos compatibles por categoría, fecha y marca/modelo. Es una ayuda de búsqueda, no una prueba de propiedad.

## Privacidad y validación humana

Las características particulares se separan del contenido público del reporte. Los candidatos devueltos a una persona reclamante contienen categoría, zona, fecha, puntaje y motivos generales. El responsable debe revisar el objeto físicamente y registrar la entrega.

# 5. Desarrollo de la solución

## 5.1 Análisis de factibilidad

### 5.1.1 Factibilidad técnica

La solución es técnicamente viable como MVP. El cliente Android contiene pantallas Compose, navegación, MVVM, Hilt, Room, WorkManager, Retrofit/Gson, CameraX, Coil y alarmas locales. El backend contiene autenticación, tablas, migraciones, funciones RPC, políticas RLS y Storage privado.

Las dependencias externas son Supabase y OpenAI para el modo semántico. La búsqueda requiere internet y una configuración correcta de los servicios.

### 5.1.2 Factibilidad económica

No existe en el repositorio una cotización ni cifras oficiales de costos. Supabase puede exigir una medida de usuarios, fotos, almacenamiento y transferencia antes de estimar una tarifa. El costo real de OpenAI depende del uso de embeddings y del plan contratado.

Para un piloto se deben medir usuarios activos, reportes creados, fotos almacenadas, solicitudes y llamadas de coincidencias. Con esos datos el área responsable podrá evaluar el plan y una previsión mensual.

### 5.1.3 Factibilidad operativa

La aplicación contiene el flujo principal, pero su operación institucional depende de:

- designar un área responsable;
- establecer horarios y lugares de recepción;
- asignar y revocar roles de encargado;
- capacitar al personal sobre validación y privacidad;
- definir protocolos para objetos sensibles;
- contar con continuidad de soporte y procedimientos alternativos ante fallos de red.

### 5.1.4 Factibilidad social

La solución puede mejorar la comunicación de pérdidas y hallazgos. Su adopción dependerá de que la comunidad comprenda que una coincidencia no confirma propiedad y que los datos se usan para coordinar una revisión responsable.

Se requiere una prueba con usuarios reales para evaluar comprensión, usabilidad y accesibilidad. No se encontraron encuestas o pruebas de campo documentadas en el repositorio.

### 5.1.5 Factibilidad legal

El tratamiento de correos, nombres, fotografías, explicaciones de propiedad y ubicaciones aproximadas debe ser revisado por las áreas legales y de privacidad de la institución.

Debe definirse:

- finalidad del tratamiento;
- responsable y encargados;
- avisos de privacidad;
- bases legales aplicables;
- plazos de conservación y eliminación;
- derechos de consulta o reclamo;
- procedimiento ante exposición o pérdida de datos.

La validación de este informe no constituye asesoramiento legal.

### 5.1.6 Factibilidad ambiental

La solución puede reducir el uso de avisos impresos y coordinación dispersa. El impacto ambiental principal se relaciona con consumo energético de dispositivos, centros de datos y almacenamiento de imágenes.

Se recomienda limitar fotos a 5 MiB, procesarlas en formato JPEG, conservarlas solo durante el periodo definido y eliminar reportes y solicitudes conforme a una política institucional.

### Dictamen

El proyecto es factible como prototipo funcional y piloto académico controlado. No debe presentarse como servicio institucional listo para producción hasta completar pruebas manuales, revisión de configuración, aprobación operativa y validación legal.

## 5.2 Tecnología de desarrollo

| Capa | Tecnología utilizada |
|---|---|
| Interfaz | Kotlin, Jetpack Compose, Material 3 |
| Navegación | Navigation Compose |
| Estado | ViewModel, StateFlow |
| Arquitectura | MVVM, Repository |
| Inyección | Hilt |
| Persistencia | Room, SQLite |
| Tareas | WorkManager, Coroutines |
| Red | Retrofit, Gson |
| Fotos | CameraX, Coil, almacenamiento privado |
| Backend | Supabase Auth, PostgreSQL, funciones RPC, Storage |
| Seguridad remota | Row Level Security, roles y secretos de servidor |
| Coincidencias IA | OpenAI Embeddings, pgvector |
| Pruebas | JUnit, Robolectric, Room testing, WorkManager testing, Compose UI testing |

### Arquitectura propuesta

```mermaid
flowchart TD
    UI[Pantallas Compose] --> VM[ViewModels]
    VM --> REP[Repositorios]
    REP --> ROOM[(Room)]
    REP --> API[Adaptadores Retrofit]
    API --> SB[Supabase]
    SB --> PG[(PostgreSQL)]
    SB --> STORAGE[(Storage privado)]
    WORK[WorkManager] --> SYNC[Sincronizadores]
    SYNC --> API
    EDGE[Edge Function] --> OAI[OpenAI Embeddings]
    EDGE --> PG
```

## 5.3 Metodología de implementación

El desarrollo fue incremental y orientado a construir primero el flujo local y después integrar seguridad y servicios remotos.

| Fase | Entregable |
|---|---|
| Inicialización | Proyecto Android y navegación básica |
| Reportes locales | Dominio, validación, Room, borradores y cancelación |
| Integración remota | Supabase Auth, Retrofit, sincronización y cola de pendientes |
| Recuperación | Solicitudes, custodia, entrega y rol de encargado |
| Cámara y alertas | CameraX, permisos, almacenamiento privado y revisiones locales |
| Coincidencias IA | Edge Function, embeddings, pgvector y resultados resumidos |
| Exposición y documentación | Seed controlado, scripts de prueba y documentos académicos |

Las migraciones fueron versionadas y las pruebas se organizaron junto al código Android y la Edge Function. No se realizó destrucción ni recarga masiva de datos existentes en las migraciones principales.

# 6. Cronograma

El repositorio permite reconstruir el siguiente cronograma a partir de los commits y documentos registrados. Las fechas representan la evolución registrada, no un plan original aprobado con recursos dedicados.

| Periodo registrado | Actividad | Estado |
|---|---|---|
| 29–30 Sep. 2026 | Creación del proyecto y actualización inicial del README | Completa |
| 1 Oct. 2026 | Primera versión base | Completa |
| 24 Oct. 2026 | Desarrollo inicial de reportes locales y pruebas | Completa |
| 12 Nov. 2026 | Cuentas, sincronización offline, recuperación y migraciones Supabase | Completa |
| 12 Nov. 2026 | Verificación inicial de funcionamiento y pruebas Android | Completa con límites documentados |
| 4 Dic. 2026 | Cámara, alertas, coincidencias OpenAI/pgvector e interfaz | Completa |
| 4 Dic. 2026 | Consolidación de README, factibilidad, SRS, SAD y informe final | Completa |
| Por definir | Prueba manual completa con dos cuentas reales y dispositivo | Pendiente |
| Por definir | Prueba institucional de usabilidad y aceptación | Pendiente |
| Por definir | Revisión legal, privacidad y operacional | Pendiente |

### Tareas posteriores recomendadas

1. aprobar el protocolo operativo;
2. preparar el entorno piloto;
3. ejecutar pruebas extremo a extremo;
4. corregir incidencias;
5. realizar pruebas de accesibilidad;
6. revisar seguridad y costos;
7. decidir una puesta en producción o mantener el estado académico.

# 7. Presupuesto

El repositorio no registra costos reales, cotizaciones o valor monetario de las horas de desarrollo. Por ello no es posible asignar un presupuesto cerrado sin inventar datos.

| Rubro | Necesidad estimada | Resultado disponible |
|---|---|---|
| Desarrollo móvil | Corrección, mantenimiento y nuevas funciones | Realizado como proyecto académico; horas no registradas |
| Desarrollo backend | Migraciones, RLS, funciones y secretos | Implementado; costo no registrado |
| Supabase | Auth, PostgreSQL, Storage y transferencia | Cuenta/proyecto configurado; plan y consumo no documentados |
| OpenAI | Embeddings remotos | Modelo configurado; consumo y costo no documentados |
| Android/dispositivos | Emulador o teléfono para pruebas | Pruebas de compilación registradas; falta prueba manual completa |
| Operación institucional | Recepción, custodia y entrega | Personal no designado oficialmente |
| Privacidad y seguridad | Revisión de políticas, retención e incidentes | Pendiente |
| Pruebas de campo | Usuarios reales y accesibilidad | Pendiente |
| Mantenimiento | Dependencias, Android, migraciones y soporte | Pendiente de estimación |

Para convertir esta estimación en presupuesto se recomienda documentar:

- horas por integrante y etapa;
- tarifa académica o laboral acordada;
- plan de Supabase vigente;
- consumo de tokens y almacenamiento;
- cantidad de dispositivos y cuentas;
- presupuesto de soporte y capacitación;
- costo de auditoría o revisión legal cuando corresponda.

# 8. Conclusiones

1. UPT Encuentra implementa un MVP funcional desde la publicación de reportes hasta el registro de una recuperación.
2. La solución combina Kotlin, Compose, MVVM, Repository, Room, WorkManager, Supabase y funciones remotas.
3. El modo offline conserva reportes y pendientes, pero no hace disponibles sin conexión todas las operaciones remotas.
4. Las coincidencias semánticas están separadas de la decisión de propiedad y no prueban automáticamente quién es propietario.
5. La privacidad se apoya en datos separados, respuestas resumidas, RLS y almacenamiento privado.
6. La validación presencial de un encargado sigue siendo indispensable.
7. Las migraciones SQL y las pruebas automatizadas permiten comprobar escenarios importantes, pero faltan pruebas manuales completas en dispositivos reales.
8. El proyecto es adecuado para demostración y piloto controlado, no para afirmar una operación institucional de producción.
9. El presupuesto no puede cerrarse con los datos disponibles y debe basarse en mediciones de piloto y cotizaciones vigentes.

# 9. Recomendaciones

1. Designar formalmente el área y las personas responsables del proceso de objetos perdidos.
2. Definir un protocolo escrito para recepción, custodia, verificación y entrega.
3. Ejecutar una prueba extremo a extremo con dos cuentas reales y una cuenta encargada.
4. Validar RLS, Storage, roles, secretos y configuración antes de cada despliegue.
5. Incorporar pruebas negativas y de regresión para operaciones ajenas o no autorizadas.
6. Realizar pruebas de usabilidad y accesibilidad con estudiantes y personal.
7. Evitar publicar descripciones, fotos o características particulares por canales informales.
8. Definir plazos de conservación y eliminación para reportes, fotos y solicitudes.
9. Preparar un canal de soporte, incidentes y reclamos.
10. Medir usuarios, fotos, almacenamiento y uso de IA durante el piloto.
11. Ajustar los umbrales semánticos con datos reales anonimizados y métricas evaluadas.
12. Mantener los escenarios de demostración separados de los datos reales.

# 10. Bibliografía

## Documentación técnica utilizada

1. Android Developers. *Jetpack Compose*. Disponible en: https://developer.android.com/compose
2. Android Developers. *ViewModel and StateFlow*. Disponible en: https://developer.android.com/topic/libraries/architecture/viewmodel
3. Android Developers. *Room Persistence Library*. Disponible en: https://developer.android.com/training/data-storage/room
4. Android Developers. *WorkManager*. Disponible en: https://developer.android.com/topic/libraries/architecture/workmanager
5. Android Developers. *CameraX*. Disponible en: https://developer.android.com/training/camerax
6. Android Developers. *Material 3*. Disponible en: https://m3.material.io/
7. Hilt. *Dependency Injection for Android*. Disponible en: https://developer.android.com/training/dependency-injection/hilt-android
8. Supabase. *Authentication*. Disponible en: https://supabase.com/docs/guides/auth
9. Supabase. *Row Level Security*. Disponible en: https://supabase.com/docs/guides/database/postgres/row-level-security
10. Supabase. *Storage*. Disponible en: https://supabase.com/docs/guides/storage
11. PostgreSQL. *Documentación oficial de PostgreSQL*. Disponible en: https://www.postgresql.org/docs/
12. pgvector. *Open-source vector similarity search for PostgreSQL*. Disponible en: https://github.com/pgvector/pgvector
13. OpenAI. *Embeddings documentation*. Disponible en: https://platform.openai.com/docs/guides/embeddings
14. Kotlin. *Documentación oficial del lenguaje Kotlin*. Disponible en: https://kotlinlang.org/docs/home.html
15. Retrofit. *A type-safe HTTP client for Android and Java*. Disponible en: https://square.github.io/retrofit/

## Documentación del proyecto

16. Universidad Privada de Tacna. *UPT Encuentra — README y documentación técnica*. Repositorio `Hashiravc/UPT-Encuentra`.
17. Archivos `docs/Factibilidad.md`, `docs/Informe_SRS.md`, `docs/Informe_SAD.md`, `docs/Diccionario_datos.md`, `docs/IMPLEMENTACION_Y_PRUEBA.md`, `docs/COINCIDENCIAS_IA.md`, `docs/PERMISOS_ANDROID.md`, `docs/ESCENARIO_EXPOSICION.md` y `docs/ACCESOS_DEMOSTRACION.md`.

# 11. Anexos

## Anexo 01. Informe de factibilidad

Documento fuente: [Estudio de factibilidad](Factibilidad.md)

Resumen: evaluación técnica, económica, operativa, social, legal y ambiental del MVP. El documento concluye que el producto es factible como prototipo/piloto controlado y requiere aprobación operativa y revisión previa a producción.

## Anexo 02. Documento de visión

El documento de visión se encuentra integrado en el [SRS](Informe_SRS.md), donde se describen misión propuesta, visión propuesta, objetivos de negocio, objetivos de diseño y alcance.

Resumen:

- visión propuesta: servir como herramienta sencilla para comunicar pérdidas y hallazgos y coordinar devoluciones responsables;
- misión propuesta: facilitar el registro y seguimiento, proteger información privada y dejar la validación final a una persona encargada;
- no constituyen declaraciones oficiales de la UPT.

## Anexo 03. Especificación de requerimientos de software (SRS)

Documento fuente: [SRS](Informe_SRS.md)

Incluye:

- introducción y contexto;
- visión y misión propuestas;
- análisis de procesos actual y propuesto;
- perfiles de usuario;
- requerimientos funcionales y no funcionales;
- casos de uso;
- modelo conceptual y lógico;
- limitaciones y pendientes.

## Anexo 04. Documento de arquitectura de software (SAD)

Documento fuente: [SAD](Informe_SAD.md)

Incluye:

- representación arquitectónica;
- vistas lógica, de proceso, desarrollo, física y datos;
- objetivos y restricciones de arquitectura;
- casos de uso y reglas de negocio;
- componentes, despliegue y calidad;
- escenarios de seguridad, usabilidad, adaptabilidad, disponibilidad y testabilidad.

## Anexo 05. Manuales y otros documentos

### Implementación y pruebas

- [Funcionamiento implementado](IMPLEMENTACION_Y_PRUEBA.md)
- [Coincidencias con OpenAI y pgvector](COINCIDENCIAS_IA.md)
- [Permisos, cámara y notificaciones](PERMISOS_ANDROID.md)
- [Escenario de exposición](ESCENARIO_EXPOSICION.md)
- [Accesos de demostración](ACCESOS_DEMOSTRACION.md)
- [Diccionario de datos](Diccionario_datos.md)
- [Primera mejora](PRIMERA_MEJORA.md)

### Manual rápido de uso

1. Registrar o iniciar sesión con una cuenta válida.
2. Elegir un reporte perdido o encontrado.
3. Completar categoría, descripción, fecha, zona y características.
4. Para un hallazgo, capturar o seleccionar una foto.
5. Guardar el reporte. Si no hay conexión, queda pendiente en el dispositivo.
6. Desde una pérdida activa, buscar posibles coincidencias.
7. Revisar únicamente el resumen publicado y enviar una explicación privada si corresponde.
8. Consultar “Mis solicitudes” para seguir el estado.
9. Con una cuenta encargada, abrir “Recepción y entrega”, registrar el área física y revisar el caso.
10. Confirmar la entrega solo después de una validación presencial.

### Manual básico de construcción

```text
1. Abrir el proyecto en Android Studio.
2. Esperar la sincronización de Gradle.
3. Configurar sdk.dir en local.properties si corresponde.
4. Verificar la URL y la clave publicable de Supabase.
5. Ejecutar en Android API 26 o superior.
6. Ejecutar pruebas con :app:testDebugUnitTest.
7. Generar el APK con :app:assembleDebug.
8. Aplicar las migraciones de Supabase en el proyecto correspondiente.
9. Configurar el secreto OPENAI_API_KEY y desplegar la Edge Function.
```

No se deben incluir contraseñas, claves administrativas ni secretos en el repositorio.
