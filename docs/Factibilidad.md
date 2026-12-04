# Estudio de factibilidad — UPT Encuentra

**Proyecto:** aplicación móvil para reportar y recuperar objetos perdidos en la Universidad Privada de Tacna (UPT).
**Tipo:** evaluación académica de factibilidad del MVP implementado.
**Alcance de la evaluación:** la aplicación Android, el backend Supabase configurado por el proyecto y el flujo de reportes, coincidencias y recuperación.

> Este estudio describe la solución y sus condiciones conocidas. No equivale a una aprobación institucional, cotización comercial, auditoría legal ni compromiso de disponibilidad del servicio.

## 1. Resumen ejecutivo

El proyecto es **técnicamente factible como MVP académico**: existe una app Android nativa con Kotlin y Jetpack Compose, almacenamiento local con Room, sincronización en segundo plano y backend Supabase para autenticación, datos y fotos privadas. La lógica principal evita exponer las características privadas de un hallazgo al usuario que busca un objeto y exige validación presencial por una persona encargada antes de registrar la entrega.

La factibilidad **operativa e institucional está condicionada** a que la UPT designe responsables, habilite un procedimiento de recepción, autorice el uso de sus instalaciones y acuerde cómo se asigna y revoca el rol de encargado. El uso piloto también depende de la configuración, continuidad y costos del proyecto Supabase. No se cuenta aquí con una medición de adopción, una prueba de usabilidad institucional ni un acuerdo formal de tratamiento de datos.

**Dictamen:** continuar como prototipo/piloto controlado, sujeto a las condiciones y validaciones de la sección 7. No se recomienda presentar el estado actual como un servicio institucional de producción.

## 2. Problema y oportunidad

Cuando una persona pierde un objeto dentro de la universidad, puede no saber si alguien lo encontró, dónde fue recibido o a quién debe contactar. La información dispersa dificulta cruzar reportes y coordinar una devolución.

UPT Encuentra propone reunir en una aplicación:

- reportes de objetos perdidos y encontrados;
- sugerencias de candidatos basadas en categoría, fecha y atributos particulares;
- solicitudes privadas con una explicación de propiedad;
- recepción y validación presencial por personal autorizado; y
- almacenamiento local para redactar y conservar reportes cuando no hay conexión.

La aplicación apoya la coordinación; **no certifica propiedad ni sustituye el procedimiento institucional de custodia**.

## 3. Factibilidad técnica

| Aspecto | Evaluación | Fundamento y condición |
|---|---|---|
| Aplicación cliente | Factible | Android nativo; Kotlin, Compose, Material 3, Navigation Compose y MVVM. `minSdk` 26 (Android 8.0). |
| Persistencia offline | Factible para el flujo implementado | Room conserva reportes, solicitudes, coincidencias y pendientes en el dispositivo. WorkManager reintenta la sincronización de acuerdo con conectividad. |
| Backend | Factible con dependencia externa | Supabase Auth, PostgreSQL/RPC, Row Level Security y Storage privado. Requiere un proyecto correctamente configurado y administrado. |
| Coincidencias | Factible para un MVP acotado | Comparación de tokens normalizados y similitud de Jaccard; no requiere IA ni servicios adicionales. Es una sugerencia, no una prueba de identidad. |
| Fotos | Factible con límites definidos | Se guardan en privado; la app reduce y convierte imágenes a JPEG, y el backend limita el objeto a 5 MiB. |
| Seguridad de acceso | Diseño viable, con validación pendiente para producción | El SQL restringe lectura directa y delega operaciones privilegiadas a funciones con autorización. La clave publicable no es un secreto de administrador; la seguridad depende de políticas y configuración correctas. |
| Escalabilidad | No determinada | El MVP consulta reportes elegibles para calcular coincidencias. No existe una prueba de carga ni un dimensionamiento para el uso de toda la universidad. |
| Mantenimiento | Viable para equipo Android con conocimientos de Kotlin y PostgreSQL | Hay separación por capas y pruebas automatizadas reportadas en la documentación de implementación. Se requiere mantener migraciones, dependencias y políticas de acceso. |

### Diagrama del flujo técnico

```mermaid
flowchart LR
    U[Estudiante o encargado] --> APP[Aplicación Android]
    APP --> ROOM[(Room local)]
    APP --> W[WorkManager]
    W --> API[Retrofit / API Supabase]
    API --> AUTH[Supabase Auth]
    API --> DB[(PostgreSQL y funciones RPC)]
    API --> STORAGE[(Storage privado)]
    DB -->|resúmenes autorizados| APP
```

### Dependencias y riesgos técnicos

1. **Conectividad:** registro, inicio de sesión inicial, búsqueda de candidatos de cuentas reales, recepción y resolución de solicitudes requieren conexión. Los reportes redactados localmente permanecen en cola hasta sincronizar.
2. **Identidad:** una cuenta sin acceso a su correo o credenciales no puede iniciar sesión. No se implementó recuperación de contraseña ni autenticación Google.
3. **Configuración:** la app requiere URL del proyecto y clave publicable en `local.properties`; el backend requiere aplicar la migración y políticas correspondientes.
4. **Sincronización:** versiones, identificadores y restricciones de propiedad protegen la consistencia; deben seguir cubriéndose con pruebas al cambiar el contrato API.
5. **Costos y disponibilidad:** dependen del proveedor, el plan elegido, el volumen de usuarios, las fotos y el tráfico. No se estiman importes sin una cotización y métricas de uso.

## 4. Factibilidad operativa

El flujo es entendible como proceso académico: la persona registra una pérdida o hallazgo, la app propone candidatos, se envía una solicitud y un encargado revisa pruebas y coordina la entrega. Para que el sistema opere en la UPT se necesita, como mínimo:

- una unidad responsable de objetos encontrados y un protocolo para recibirlos, custodiarlo y entregarlos;
- responsables identificados para conceder, revisar y revocar el rol `encargado`;
- capacitación breve para encargados sobre validación presencial y privacidad;
- un canal institucional para dudas, incidentes, objetos sensibles y reclamos;
- una política de retención y eliminación de reportes, solicitudes y fotos; y
- un mecanismo para atender fallos de red, cuentas bloqueadas y dispositivos perdidos.

La aplicación ya distingue un espacio de demostración local del espacio de cuenta autenticada. Importar reportes demostrativos está sujeto a una confirmación explícita de la persona usuaria. Los escenarios de `supabase/seed_exposicion.sql` son datos de demostración y no deben confundirse con reportes institucionales reales.

## 5. Factibilidad económica

No se dispone de presupuesto, tarifas seleccionadas del proveedor, volumen esperado ni costo de horas del equipo. Por ello, no se asigna un importe ficticio. Para un piloto pequeño, el costo de infraestructura puede ser bajo o estar cubierto por un plan gratuito, **pero esto debe confirmarse antes de desplegar**.

| Rubro | Necesidad |
|---|---|
| Desarrollo y mantenimiento | Horas para corregir incidencias, actualizar Android/dependencias, mantener SQL y atender cambios del proceso. |
| Backend y almacenamiento | Supabase (base de datos, autenticación, transferencia y fotos) según límites y plan vigentes. |
| Operación | Tiempo del personal designado para recibir, custodiar y entregar objetos. |
| Dispositivos y conectividad | Dispositivo Android compatible y conectividad en los puntos donde se registren o resuelvan solicitudes. |
| Seguridad y privacidad | Revisión de configuración, políticas, permisos, retención y respuesta ante incidentes. |

**Recomendación económica:** medir usuarios activos, número/tamaño de fotos, almacenamiento, solicitudes y consumo durante un piloto; después estimar el costo mensual con la tarifa real del plan y una previsión de crecimiento.

## 6. Factibilidad legal, ética y privacidad

Esta sección identifica cuestiones que debe resolver la institución; **no constituye asesoramiento legal**.

- La app procesa datos de cuenta (correo y nombre), descripciones, ubicaciones aproximadas dentro del campus, explicaciones de propiedad y fotos de objetos. Las fotos podrían contener accidentalmente datos personales.
- Deben definirse finalidad, base legal aplicable, información al usuario, responsable del tratamiento, plazos de conservación, canal de derechos y procedimiento de incidentes según normativa aplicable en Perú y políticas UPT.
- Las características particulares se tratan como información privada para puntuar candidatos. En la búsqueda en línea, el usuario recibe solo un resumen (categoría, zona, fecha, puntaje y motivos generales); no recibe las pruebas privadas ni la foto del hallazgo antes de la revisión autorizada.
- El rol encargado habilita acceso operativo a información de reclamaciones. Su asignación administrativa y revisión periódica son indispensables.
- La validación presencial es una decisión humana. La app registra una acción del encargado, no verifica físicamente el objeto ni garantiza una reclamación legítima.
- Se recomienda no incluir en una foto documentos, rostros u otra información sensible; también conviene publicar el objeto con descripciones que no revelen todas las señales distintivas.

## 7. Riesgos y mitigaciones

| Riesgo | Impacto | Mitigación propuesta |
|---|---|---|
| Reclamación fraudulenta o error de coincidencia | Entrega a persona equivocada | No automatizar la aprobación; exigir recepción y verificación presencial por encargado; comunicar que el puntaje no prueba propiedad. |
| Exposición de datos o fotos | Pérdida de privacidad | Mantener bucket privado, RLS, RPC autorizadas, mínimos datos de candidatos, revisión de políticas y pruebas negativas con cuentas separadas. |
| Cuenta encargada comprometida o asignada incorrectamente | Acceso indebido y entregas incorrectas | Asignación por administración, revisión periódica, revocación rápida y credenciales robustas del proveedor. |
| Sincronización pendiente o interrupción del servicio | Retrasos o confusión de estado | Mostrar estados de sincronización, conservar pendientes, verificar reintentos y establecer un procedimiento alternativo en recepción. |
| Sobreconsumo de almacenamiento o cuotas | Interrupción o costo inesperado | Límite de 5 MiB por foto, revisar cuotas y alertas, definir retención y analizar métricas. |
| Baja adopción | El sistema no conecta reportes suficientes | Piloto acotado, comunicación en campus y evaluación de usabilidad con usuarios reales. |
| Datos de demostración confundidos con datos reales | Decisiones basadas en información ficticia | Etiquetar escenarios de prueba, separar ambientes y no cargar seeds en producción. |

## 8. Conclusión y condiciones para avanzar

La solución es **factible como prototipo funcional** porque la tecnología y el flujo central están implementados. Su operación real depende menos de nuevas capacidades técnicas básicas que de gobernanza, seguridad, validación de usuarios y presupuesto.

Antes de un piloto institucional:

1. obtener aprobación del área responsable y definir el protocolo de custodia/entrega;
2. revisar la migración, permisos RLS, Storage y gestión de roles en un entorno controlado;
3. aprobar avisos, retención y tratamiento de datos con las áreas pertinentes;
4. realizar pruebas manuales de extremo a extremo con dos cuentas reales y un encargado;
5. ejecutar pruebas de usabilidad y accesibilidad con usuarios de la comunidad; y
6. fijar límites operativos, monitoreo, respaldo y responsable de soporte.

## Referencias del repositorio

- [README del proyecto](../README.md)
- [Funcionamiento y prueba implementados](IMPLEMENTACION_Y_PRUEBA.md)
- [Especificación de requisitos (SRS)](SRS.md)
- [Arquitectura del software (SAD)](SAD.md)
- [Informe final](INFORME_FINAL.md)
