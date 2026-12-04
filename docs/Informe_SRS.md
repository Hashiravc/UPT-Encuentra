# SRS — Especificación de requisitos de software

**Producto:** UPT Encuentra
**Versión del documento:** 1.0
**Estado:** especificación del MVP existente; distingue requisitos implementados y límites conocidos.

## 1. Introducción

### 1.1 Propósito

Definir requisitos funcionales, reglas de negocio, interfaces y atributos de calidad para la aplicación Android UPT Encuentra y su backend Supabase. El público objetivo son estudiantes, usuarios autenticados y personal autorizado de la UPT; también sirve como base para pruebas y evolución del proyecto.

### 1.2 Alcance del producto

La aplicación permite registrar reportes de objetos perdidos y encontrados, conservarlos localmente, sincronizarlos con el backend, sugerir coincidencias, iniciar solicitudes de recuperación y apoyar a encargados en la recepción y entrega.

```mermaid
flowchart TB
    U[Usuario autenticado] -->|reporta / consulta| M[UPT Encuentra]
    M -->|resúmenes de candidatos| U
    U -->|explicación de propiedad| M
    E[Encargado autorizado] -->|recepción / verificación / resolución| M
    M <--> A[Supabase Auth, PostgreSQL RPC y Storage privado]
    M <--> L[(Room en el dispositivo)]
```

La solución es una herramienta de coordinación, no un sistema de inventario institucional completo ni un mecanismo automático de prueba de propiedad.

### 1.3 Definiciones y abreviaturas

| Término | Definición |
|---|---|
| Reporte perdido | Registro realizado por quien busca un objeto (`PERDIDO`). |
| Reporte encontrado / hallazgo | Registro de un objeto encontrado (`ENCONTRADO`), que requiere foto y área de entrega. |
| Características generales | Categoría, marca, modelo, color, ubicación pública y fecha del evento. |
| Características particulares | Señal, accesorios e inscripción; sirven como evidencia privada para la comparación. |
| Coincidencia | Candidato generado por reglas deterministas. No confirma propiedad. |
| Solicitud | Reclamación con explicación privada asociada a una coincidencia. |
| Encargado | Usuario al que la administración asignó el rol autorizado para atender recepción y recuperación. |
| Offline first | Los datos se observan desde Room y se encolan para sincronización cuando sea posible. |
| RLS | Row Level Security de PostgreSQL, que limita filas visibles según identidad y políticas. |

## 2. Usuarios y entorno

| Actor | Responsabilidad | Permisos principales |
|---|---|---|
| Usuario autenticado | Registrar pérdida/hallazgo, buscar y reclamar | Consultar sus reportes, resúmenes de candidatos y sus solicitudes. |
| Encargado autorizado | Atender los objetos recibidos y reclamos | Consultar hallazgos/sus solicitudes, registrar recepción y resolver solicitud tras validación presencial. |
| Administrador de backend | Gestionar proyecto, migraciones y roles | Asignar o revocar rol operativo y configurar infraestructura; no es una función de la app. |
| Usuario en modo demostración | Probar el recorrido sin cuenta remota | Datos locales aislados; no publica información ni opera como cuenta institucional. |

**Entorno cliente:** Android 8.0 (API 26) o superior; app Kotlin/Compose.
**Servicios:** Supabase Auth, PostgreSQL con funciones RPC y políticas, Storage privado.
**Conectividad:** acceso a internet requerido para autenticación inicial y operaciones remotas; creación local de reportes disponible offline.

## 3. Requisitos funcionales

Prioridad: **MVP** = esencial al flujo; **Importante** = necesario para una operación íntegra; **Fuera** = no incluido en la versión documentada.

| ID | Requisito | Prioridad | Estado conocido |
|---|---|---|---|
| RF-01 | El sistema permitirá registrar una cuenta con nombre, correo y contraseña mediante Supabase Auth. | MVP | Implementado; requiere conectividad y confirmación de correo si Supabase la solicita. |
| RF-02 | El sistema permitirá iniciar y cerrar sesión; renovará la sesión remota cuando corresponda. | MVP | Implementado. La sesión se conserva cifrada con Android Keystore; la contraseña no se almacena. |
| RF-03 | El sistema mostrará un espacio local de demostración separado de la cuenta autenticada. | Importante | Implementado; la importación de datos de demostración requiere confirmación explícita. |
| RF-04 | El usuario podrá crear reportes `PERDIDO` y `ENCONTRADO` con categoría, descripción, fecha, zona, referencia, atributos generales y al menos una característica particular. | MVP | Implementado con validación en cliente y servidor. |
| RF-05 | Un reporte `ENCONTRADO` requerirá área de entrega y foto JPEG válida. | MVP | Implementado; la foto se reduce localmente y el servidor acepta hasta 5 MiB. |
| RF-06 | El usuario podrá consultar sus reportes y abrir el detalle de cada uno. | MVP | Implementado con Room y sincronización de reportes propios. |
| RF-07 | El usuario podrá cancelar un reporte activo sin editar las características publicadas. | Importante | Implementado; el estado y la versión se validan en cliente y backend. |
| RF-08 | El sistema conservará reportes localmente y añadirá la operación a una cola persistente de sincronización. | MVP | Implementado mediante Room y WorkManager; errores transitorios se reintentan. |
| RF-09 | El sistema sincronizará por cuenta y evitará que un trabajador de una sesión anterior procese los datos de otra cuenta. | Importante | Implementado con comprobaciones de identidad antes/durante sincronización. |
| RF-10 | El titular podrá buscar coincidencias para un reporte perdido activo. | MVP | Implementado; en cuenta real requiere conexión. El modo demostración compara registros locales. |
| RF-11 | Una coincidencia requerirá similitud en al menos una característica particular; atributos generales por sí solos no bastarán. | MVP | Implementado en Kotlin y SQL con umbral de similitud y puntaje. |
| RF-12 | El candidato remoto mostrará solo resumen autorizado y no expondrá al solicitante la descripción privada, foto ni características particulares del hallazgo. | MVP | Implementado mediante RPC y permisos de base de datos. |
| RF-13 | El usuario podrá enviar una explicación privada de propiedad vinculada a un candidato; longitud permitida de 10 a 1000 caracteres. | MVP | Implementado; se conserva localmente hasta su envío cuando es una cuenta autenticada. |
| RF-14 | El usuario podrá consultar el estado de sus solicitudes. | MVP | Implementado; los cambios remotos se descargan al sincronizar. |
| RF-15 | Solo una cuenta con rol `encargado` podrá consultar las vistas operativas y recibir un hallazgo. | MVP | Implementado en la app y validado en funciones SQL. |
| RF-16 | El encargado podrá registrar área de recepción y resolver solicitudes como aprobadas/rechazadas o entregadas, según el estado válido y la validación presencial. | MVP | Implementado; las acciones de encargado requieren conexión. |
| RF-17 | Al registrar una entrega, el servidor actualizará los estados pertinentes, registrará el evento y rechazará reclamaciones incompatibles. | Importante | Implementado en transacción SQL. |
| RF-18 | El usuario podrá cargar una foto privada para reportes encontrados y descargarla solo si la política lo autoriza. | MVP | Implementado con bucket privado, rutas por cuenta/reporte/hash y límite de tamaño. |
| RF-19 | El usuario recibirá indicación del estado de sincronización, como espera, sincronizando, actualizado, sin conexión, sesión vencida o error. | Importante | Estados definidos en sincronizador; verificar representación de cada estado en UI al ampliar pruebas de interfaz. |

## 4. Reglas de negocio

1. Un reporte tiene identidad estable y versión positiva. Se crea activo con versión 1.
2. Las características originales publicadas no se editan. El cliente puede cancelar un reporte activo; otros cambios de estado se ejecutan mediante operaciones autorizadas.
3. Para crear un reporte se exige por lo menos una señal, accesorio o inscripción (cada texto particular hasta 160 caracteres).
4. Un hallazgo requiere una foto y un área de entrega; una pérdida no exige foto.
5. La fecha del evento no puede ser futura. Las coincidencias consideran el intervalo entre un día antes y 30 días después, sujeto a compatibilidad de categoría y criterios de producto.
6. La similitud de texto usa tokens normalizados y similitud de Jaccard; se exige al menos 0.6 en algún atributo particular y puntaje final redondeado de al menos 35. El máximo mostrado es 100.
7. Marca/modelo incompatibles, cuando ambos están informados, descartan al candidato. Coincidir solo en marca, modelo y color no crea una coincidencia.
8. Solo se buscan reportes encontrados de otra persona, en estados activos o en custodia. Una coincidencia no implica aprobación.
9. La solicitud debe incluir explicación entre 10 y 1000 caracteres. No se permiten solicitudes activas duplicadas para el mismo candidato según las restricciones del servidor.
10. Para aprobar una solicitud se requiere rol encargado, hallazgo en custodia, pérdida activa y confirmación de propiedad verificada. Para marcar entregada se requiere solicitud aprobada y nueva validación.
11. Al entregar, los dos reportes pasan a `RECUPERADO`, se registra la entrega, se rechazan otras solicitudes pendientes/aprobadas del hallazgo y se desactivan coincidencias relacionadas.
12. Las operaciones de encargo/entrega no se realizan offline. Un rol `encargado` se asigna administrativamente; el registro normal no lo concede.

### Estados principales

```mermaid
stateDiagram-v2
    [*] --> ACTIVO: crear reporte
    ACTIVO --> CANCELADO: titular cancela
    ACTIVO --> EN_CUSTODIA: encargado recibe hallazgo
    ACTIVO --> RECUPERADO: entrega confirmada
    EN_CUSTODIA --> RECUPERADO: entrega confirmada
```

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE: reclamación creada
    PENDIENTE --> APROBADA: custodia y propiedad verificadas
    PENDIENTE --> RECHAZADA: encargado rechaza
    APROBADA --> RECHAZADA: encargado revoca
    APROBADA --> ENTREGADA: devolución validada
```

## 5. Requisitos no funcionales

| ID | Requisito | Criterio / estado |
|---|---|---|
| RNF-01 Seguridad | Denegar por defecto lectura de datos ajenos y de Storage; aplicar autenticación/RLS y autorización de rol en servidor. | La migración configura políticas y funciones. Requiere auditoría de despliegue antes de producción. |
| RNF-02 Privacidad | No exponer características particulares ni foto de un hallazgo al solicitante en respuestas de coincidencias. | Respuesta de búsqueda limitada a categoría, zona, fecha, puntaje y motivos generales. |
| RNF-03 Offline | Guardar localmente reportes y pendientes durante una desconexión y conservarlos hasta confirmación de sincronización. | Implementado; la búsqueda online y el proceso de entrega siguen sujetos a conexión. |
| RNF-04 Consistencia | No borrar una operación pendiente por confirmación de una versión anterior ni mezclar datos de cuentas distintas. | Identidad de cuenta y versión comprobadas en repositorio/sincronizador. |
| RNF-05 Compatibilidad | Ejecutarse en dispositivos Android API 26 o superior. | Configurado como `minSdk = 26`. |
| RNF-06 Integridad de fotos | Limitar el tipo a JPEG y tamaño a 5 MiB; verificar ruta y huella SHA-256. | Implementado en cliente/backend. |
| RNF-07 Usabilidad | Facilitar reportar, buscar, reclamar y revisar estados desde pantallas móviles. | Flujo UI implementado; evaluación formal con usuarios no documentada. |
| RNF-08 Mantenibilidad | Mantener separación UI/ViewModel/Repository/DAO/API y migraciones de Room/SQL. | Arquitectura implementada; conservar pruebas ante cambios. |
| RNF-09 Rendimiento | Las operaciones comunes deben ser utilizables en red móvil habitual. | No hay SLA ni medición cuantitativa documentada; medir en piloto. |
| RNF-10 Disponibilidad | La continuidad remota depende del servicio y conectividad; el modo local mitiga ciertas interrupciones. | No se declara disponibilidad garantizada. |
| RNF-11 Accesibilidad | Textos legibles, controles etiquetados y navegación usable con asistencia Android. | Requiere evaluación específica con TalkBack y pruebas con usuarios. |
| RNF-12 Observabilidad | Comunicar fallos de sincronización y permitir reintento sin descartar datos. | Worker distingue errores; validar cobertura de mensajes visibles en interfaz. |

## 6. Interfaces externas

### 6.1 Interfaz de usuario

Pantallas principales: acceso/registro, inicio, reportes, formularios de pérdida y hallazgo, detalle, coincidencias, verificación/explicación, solicitudes y panel de encargado. Navegación con Jetpack Navigation Compose.

### 6.2 Interfaces de software

- **Supabase Auth:** registro, contraseña, refresh token y cierre de sesión.
- **PostgREST/RPC:** `guardar_reporte`, `mis_reportes`, `buscar_coincidencias`, `solicitar_recuperacion`, `hallazgos_encargado`, `solicitudes_encargado`, `recibir_hallazgo` y `resolver_solicitud`.
- **Supabase Storage:** subida/descarga autenticada en bucket `fotos-reportes`.
- **Room:** tablas locales descritas en el [diccionario de datos](DICCIONARIO_DATOS.md).
- **WorkManager:** trabajo de sincronización asociado a cuenta y conectividad.

### 6.3 Restricciones

- URL y clave publicable de Supabase se configuran localmente; no incluir credenciales administrativas en el cliente.
- El registro puede requerir confirmación por correo del proyecto Supabase.
- No están implementados recuperación de contraseña, inicio con Google, panel administrativo ni notificaciones push.
- El idioma de los documentos y el flujo actual es español.

## 7. Casos de uso

### CU-01 — Publicar reporte

**Actor:** usuario autenticado o usuario de demostración.
**Precondición:** sesión local o demostración activa.
**Flujo principal:** seleccionar perdido/encontrado → completar campos → validar fecha y campos → importar foto si es hallazgo → guardar en Room → programar envío si corresponde → mostrar reporte.
**Alternativas:** datos inválidos muestran errores; si no hay red el reporte queda pendiente; si se cancela el formulario no se crea reporte.
**Postcondición:** reporte visible en el espacio de la cuenta/identidad activa.

### CU-02 — Buscar una coincidencia

**Actor:** propietario de un reporte perdido activo.
**Precondición:** reporte sincronizado para cuenta real, o datos disponibles localmente en demostración.
**Flujo principal:** abrir detalle → buscar coincidencias → backend compara atributos privados → app guarda resúmenes → usuario revisa puntajes y motivos.
**Alternativas:** sin conexión en cuenta real no se consultan candidatos nuevos; no encontrar resultados es un resultado válido.
**Postcondición:** candidato mostrado sin pruebas privadas del otro usuario.

### CU-03 — Solicitar recuperación

**Actor:** propietario de pérdida.
**Precondición:** coincidencia disponible.
**Flujo principal:** elegir candidato → describir una prueba de propiedad → validar longitud → guardar solicitud → enviar/reintentar → consultar estado.
**Alternativas:** solicitud duplicada activa o candidato ya no válido genera error y no se presenta como aprobada.
**Postcondición:** solicitud local pendiente o solicitud remota `PENDIENTE`.

### CU-04 — Recibir y entregar objeto

**Actor:** encargado autorizado.
**Precondición:** sesión remota con rol `encargado`; hallazgo y solicitud disponibles.
**Flujo principal:** registrar recepción y área → revisar evidencia con reclamante → marcar aprobación solo tras verificación presencial → al devolver el objeto, confirmar entrega con validación → servidor actualiza estados y registra evento.
**Alternativas:** rol ausente, objeto no en custodia, pérdida inactiva o propiedad no verificada impide la transición.
**Postcondición:** solicitud `ENTREGADA`, reportes `RECUPERADO` y reclamaciones incompatibles cerradas.

## 8. Criterios de aceptación mínimos

- Crear una pérdida con un atributo particular válido y verla tras reiniciar la app.
- Crear un hallazgo con foto; rechazar formulario sin foto o sin características particulares.
- Sin red, crear un reporte y comprobar que la cola lo conserva; reconectar y confirmar sincronización.
- En dos cuentas, comprobar que el candidato compatible se resume sin revelar foto o atributos privados.
- Comprobar que similitud solo en categoría/marca/modelo/color no genera candidato.
- Intentar acceder a operaciones de encargado con rol normal y verificar rechazo en servidor.
- Verificar que no se aprueba una reclamación si no hay custodia o validación presencial.
- Confirmar que la entrega cierra los reportes y otras solicitudes correspondientes.

## 9. Trazabilidad

| Requisito / tema | Implementación / evidencia |
|---|---|
| Flujo de usuario y pantallas | `app/src/main/java/com/example/uptencuentra/ui/screens/` y `navigation/` |
| Reglas de coincidencia | `domain/service/MotorCoincidencias.kt`; funciones SQL en migración |
| Persistencia offline | `data/repository/OfflineFirstReporteRepository.kt`, Room y `data/sync/` |
| Privacidad y permisos remotos | `supabase/migrations/20261112_cuentas_fotos_recuperacion.sql` |
| Escenario de prueba | `supabase/seed_exposicion.sql`, `supabase/verificar_exposicion.sql` |
| Pruebas y ejecución | [Funcionamiento y prueba implementados](IMPLEMENTACION_Y_PRUEBA.md) |

## 10. Fuera de alcance y pendientes

No se incluyen IA, reconocimiento de imágenes, chat, notificaciones push, mapa/GPS, panel web, recuperación de contraseñas, autenticación Google, soporte iOS ni prueba automática de identidad/propiedad. Quedan como validaciones de siguiente etapa: pruebas manuales completas con dos cuentas, evaluación de usabilidad/accesibilidad, pruebas de carga, revisión institucional de privacidad y plan de operación/soporte.

