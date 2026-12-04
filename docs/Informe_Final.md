# Informe final — UPT Encuentra

**Proyecto académico:** Soluciones Móviles I y Patrones de Software
**Institución:** Universidad Privada de Tacna (UPT)
**Producto:** aplicación móvil Android para reportar, buscar y recuperar objetos perdidos
**Equipo listado en el README:** Ariana Byanca Sofía Espinoza Castañeda, Hashira Belén Vargas Candia, Richard Podesta y un integrante pendiente de completar.
**Docente indicado en el README:** ING. ALBERTO JOHNATAN FLORES RODRIGUEZ.

> Este informe consolida el estado descrito en el repositorio. Los resultados de compilación y pruebas citados abajo corresponden a la verificación registrada en `docs/IMPLEMENTACION_Y_PRUEBA.md`; no se vuelven a afirmar como una ejecución realizada durante la redacción de este documento.

## 1. Resumen

UPT Encuentra es una aplicación Android que organiza el ciclo de reporte, búsqueda de coincidencias, reclamación y recuperación de objetos en el campus. La aplicación usa Kotlin, Jetpack Compose, Room y WorkManager; el backend usa Supabase Auth, PostgreSQL con funciones y políticas de acceso, y Storage privado para fotos.

El resultado es un MVP funcional orientado a demostración y evaluación académica. Incluye reportes perdidos/encontrados, funcionamiento offline para creación local, sincronización en segundo plano, candidatos por reglas deterministas, solicitudes privadas y herramientas para que un encargado registre recepción y devolución después de verificar presencialmente la propiedad.

## 2. Problema, objetivo y alcance

### Problema

La comunicación sobre objetos perdidos suele estar dispersa y quien pierde un objeto puede no saber si alguien lo encontró o dónde se encuentra. La falta de un canal común dificulta relacionar reportes y seguir la devolución.

### Objetivo general

Desarrollar una aplicación móvil para facilitar la publicación y consulta de reportes de objetos perdidos/encontrados en la UPT, apoyar la identificación de candidatos compatibles y registrar un flujo de recuperación con intervención humana.

### Objetivos específicos

- Capturar datos descriptivos y particulares del objeto.
- Conservar reportes pendientes localmente y sincronizarlos con conectividad.
- Generar sugerencias de coincidencia sin exponer los datos particulares del hallazgo al solicitante.
- Registrar una solicitud con explicación privada de propiedad.
- Apoyar recepción, custodia y devolución mediante un rol encargado.

### Fuera del alcance logrado

No hay IA ni reconocimiento de imagen, chat, GPS/mapa, notificaciones push, aplicación iOS, panel administrativo, recuperación de contraseña, autenticación Google ni evaluación automática de propiedad.

## 3. Solución construida

### Funcionalidades

1. Registro e inicio de sesión por correo/contraseña con Supabase Auth.
2. Sesión persistida cifrada con Android Keystore; no se almacena contraseña.
3. Espacio local de demostración separado de la cuenta remota.
4. Creación de reportes perdidos y encontrados, validación de campos y estados.
5. Persistencia local Room y cola de pendientes; WorkManager sincroniza al recuperar conectividad.
6. Carga de foto privada para reportes encontrados.
7. Coincidencias por similitud de atributos privados, compatibles con la regla local y la regla SQL del backend.
8. Solicitudes de recuperación con explicación privada.
9. Operaciones de encargado para registrar recepción, revisar y cerrar la devolución tras validación presencial.

### Recorrido del sistema

```mermaid
flowchart LR
    A[Reportar pérdida / hallazgo] --> B[Guardar localmente]
    B --> C[Sincronizar con Supabase]
    C --> D[Buscar candidato compatible]
    D --> E[Enviar explicación privada]
    E --> F[Encargado recibe y revisa]
    F --> G[Validación presencial]
    G --> H[Registrar devolución]
    H --> I[Actualizar estados y solicitudes]
```

### Tecnologías

| Área | Tecnologías principales |
|---|---|
| Cliente | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Arquitectura | MVVM, StateFlow, Repository, Hilt |
| Persistencia y tareas | Room, Coroutines, WorkManager |
| Red | Retrofit, Gson |
| Fotos | Coil, almacenamiento local privado, Supabase Storage privado |
| Backend | Supabase Auth, PostgreSQL, Row Level Security, funciones RPC |
| Pruebas | JUnit, Robolectric, Room testing, WorkManager testing, pruebas instrumentadas |

Ver el [SAD](SAD.md) para componentes, secuencias y despliegue.

## 4. Privacidad y reglas de recuperación

Las características particulares (señales, accesorios e inscripciones) sirven para decidir si dos reportes merecen mostrarse como candidatos. La función remota devuelve un resumen con categoría, zona, fecha, puntaje y motivos generales; no devuelve al solicitante la foto ni las características privadas del hallazgo.

Un candidato no confirma propiedad. El solicitante debe ofrecer una explicación y el encargado debe recibir el objeto y verificar presencialmente la reclamación. El servidor aplica transiciones de estado, registra la entrega y cierra solicitudes incompatibles. La aplicación no verifica biometría, desbloqueo del dispositivo ni otro mecanismo automático de identidad.

El bucket de fotos se configura privado. La migración limita el tipo a JPEG y el tamaño a 5 MiB. Los permisos reales dependen de que la configuración de Supabase coincida con la migración y se mantenga correctamente.

## 5. Pruebas y resultados registrados

La documentación de implementación informa lo siguiente:

- compilación Android debug correcta;
- 29 pruebas de Kotlin, Room, sincronización y motor de coincidencias correctas;
- lint Android correcto;
- migración probada en PostgreSQL local, incluyendo restricciones de acceso, idempotencia y entrega;
- migración aplicada en Supabase y comprobación de conservación de datos y bucket privado;
- script de exposición con 10 reportes, 5 fotos, 3 solicitudes y 1 recepción, además de los datos anteriores existentes en ese escenario;
- verificación de acceso denegado para una cuenta no autorizada a reportes, pruebas y fotos ajenas, según el registro del escenario.

**Limitación explícita de pruebas:** la misma documentación indica que no se realizó todavía una prueba manual completa con dos cuentas reales ni instalación en emulador, ya que no había dispositivo conectado en esa verificación. Los resultados anteriores no sustituyen esa prueba ni una prueba de aceptación institucional.

El [escenario de exposición](ESCENARIO_EXPOSICION.md) explica cómo presentar el seed. Es un conjunto de demostración y no debe cargarse en un entorno de producción.

## 6. Evaluación frente a objetivos

| Objetivo | Resultado documentado |
|---|---|
| Crear y consultar reportes | Cubierto por formularios, vistas Room y endpoints remotos. |
| Mantener trabajo ante desconexión | Cubierto para creación/guardado local y cola de sincronización. La búsqueda real y las acciones del encargado requieren conexión. |
| Recomendar coincidencias privadas | Cubierto mediante reglas deterministas; no es IA ni prueba de propiedad. |
| Coordinar reclamación | Cubierto por solicitud, seguimiento de estado y panel de encargado. |
| Registrar recuperación responsable | Cubierto por estado de custodia, validación de encargado y registro de entrega. |
| Demostrar seguridad de operación real | Parcial: hay políticas y comprobación documentada del escenario; falta una prueba manual completa de aceptación y revisión independiente antes de producción. |

## 7. Limitaciones y trabajo futuro

1. **Prueba integral de campo:** ejecutar flujo completo en dispositivos reales con dos cuentas y una cuenta encargada.
2. **Operación institucional:** acordar unidad responsable, horarios, lugares de recepción, protocolos para objetos sensibles y continuidad fuera de línea.
3. **Seguridad:** revisar RLS, Storage, manejo de roles, sesión y configuración remota; añadir pruebas de regresión para cada política.
4. **Privacidad:** definir avisos, retención, eliminación, soporte al usuario y gestión de incidentes con las áreas responsables.
5. **Usabilidad y accesibilidad:** realizar pruebas con estudiantes y personal, incluyendo TalkBack y escalado de texto.
6. **Autenticación:** valorar recuperación segura de contraseña y métodos aprobados institucionalmente.
7. **Escala/operación:** medir volumen de fotos y uso; definir límites, monitoreo, copias de seguridad y costos.
8. **Calidad de coincidencia:** evaluar falsos positivos/negativos con datos reales anonimizados y ajustar umbrales bajo criterio institucional.

## 8. Conclusiones

- Se implementó una solución móvil que abarca el flujo principal desde el reporte hasta la recuperación registrada.
- La arquitectura offline-first mejora la continuidad al redactar reportes, pero no hace que toda operación esté disponible sin red.
- La privacidad de candidatos es parte fundamental del diseño: el sistema comparte resúmenes y conserva las pruebas privadas en operaciones autorizadas.
- La intervención humana es indispensable para decidir si una reclamación es legítima.
- El proyecto es apto para demostración y piloto controlado, pero no debe considerarse todavía un servicio institucional listo para producción sin pruebas reales, revisión de privacidad y acuerdo operativo.

## 9. Documentos relacionados

- [Estudio de factibilidad](ESTUDIO_FACTIBILIDAD.md)
- [Misión y visión](MISION_Y_VISION.md)
- [SRS — Especificación de requisitos](SRS.md)
- [SAD — Arquitectura](SAD.md)
- [Diccionario de datos](DICCIONARIO_DATOS.md)
- [Funcionamiento y prueba](IMPLEMENTACION_Y_PRUEBA.md)
- [README principal](../README.md)
