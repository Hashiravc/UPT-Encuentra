# Coincidencias con OpenAI y pgvector

Android conserva MVVM, Repository, Adapter, Hilt y Room. `CoincidenciasAdapter` llama
a `functions/v1/coincidencias-ia` con la sesion de Supabase y el ID de la perdida.
La clave OpenAI se guarda como secreto del servidor. `ConfiguracionOpenAI.kt`
contiene la ruta de la funcion; el campo de clave se mantiene vacio para no
incluir un secreto en el APK. La clave local existente se traslado a `server/.env`.

## Flujo

1. Supabase Auth verifica al usuario. La perdida debe ser suya y estar activa.
2. PostgreSQL selecciona hasta 40 hallazgos de otras personas con categoria, fecha,
   marca y modelo compatibles. No se descarga toda la base al telefono ni al modelo.
3. Se compara la huella del texto con los embeddings persistidos. Solo los faltantes
   se generan, en una llamada por lote, con `text-embedding-3-small`, 512 dimensiones.
4. El texto contiene descripcion, marca, modelo y color. No incluye autores,
   correos, fotos, senales privadas, inscripciones ni accesorios privados.
5. PostgreSQL/pgvector calcula distancia coseno exacta sobre candidatos compatibles,
   exige similitud >= 0.78 y devuelve como maximo cinco sugerencias ordenadas.
   El puntaje combina similitud, fecha y zona; no expresa probabilidad de propiedad.
6. Room conserva los resúmenes. La entrega sigue requiriendo la validacion presencial
   del encargado. Una solicitud se revalida contra el estado actual en el servidor.

Es una busqueda semantica, sin agente conversacional ni llamadas por cada pareja.
Los vectores se generan al buscar por primera vez (indexacion diferida), no al
registrar. Cambiar los campos indexados invalida su huella. Se evita una nueva
busqueda de la misma cuenta durante diez segundos. La eleccion inicial de umbral
se comprobo con ejemplos sinteticos; requiere evaluar mas casos reales.

La base remota ya tenia un motor gte-small no versionado en este repositorio.
Se conserva como `privado.puntuar_pre_openai` para los reportes sin vectores nuevos.
No se borran sus tablas o funcion Edge `coincidencias`. La migracion nueva tambien
puede ejecutarse despues de la migracion original incluida en Git.

Si la funcion IA devuelve 404/502/503/504, Android intenta las reglas existentes;
esos resultados conservan sus motivos originales, sin etiquetarse como IA. Los
errores de permisos, sesion y limite se muestran sin ocultarlos. Sin internet se
conservan los resultados descargados; en demostracion funciona el motor local
de reglas, no OpenAI.

## Despliegue

- Aplicar `supabase/migrations/20261204_coincidencias_vectoriales.sql` en SQL Editor.
- Guardar `OPENAI_API_KEY` en Edge Functions > Secrets.
- Desplegar `coincidencias-ia`. Por CLI: `supabase functions deploy coincidencias-ia`.
  Por editor web, `node server/preparar-despliegue.mjs` genera una entrada unica.
- Se conserva la verificacion JWT de la plataforma y la funcion vuelve a validar
  el usuario consultando Auth. No se usa la clave publica como si fuera una sesion.

## Pruebas reproducibles

Desde la raiz del proyecto:

```text
node --test supabase/functions/coincidencias-ia/core.test.mjs
gradlew.bat testDebugUnitTest assembleDebug
node server/probar-openai.mjs
node server/probar-integracion.mjs
```

La integracion crea dos cuentas exclusivamente para pruebas y diez reportes.
Las credenciales y los identificadores quedan en archivos `server/.test-*`,
excluidos de Git. Para verlos en Android, iniciar sesion con la cuenta de
`perdidas` y sincronizar. Buscar las referencias `IA-FACIL` y `IA-DIFICIL`.
La cuenta `hallazgos` permite consultar los encontrados. No se asignan roles
administrativos ni se simulan entregas.

Los casos incluyen billetera con descripcion identica, memoria USB/pendrive con
sinonimos, auriculares/caja de recarga, distractores, marca contradictoria y
hallazgo cancelado. Se exige que el esperado aparezca primero y que los negativos
se excluyan. Se comprueba tambien el rechazo de sesiones invalidas y perdidas ajenas.
Los resultados sin secretos se guardan en `server/resultados/`.

## Compatibilidad local y aspecto

Se conserva el campo nullable `tipoObjeto` que ya existia en la base version 4 del
emulador y en Supabase, y se agrega la migracion Room 3 → 4 para instalaciones
anteriores. El campo se conserva al sincronizar, serializar y cancelar reportes;
no se hace una migracion destructiva ni se borran datos para abrir la app.

La interfaz utiliza tonos granate suaves, fondo neutro, tarjetas claras, bordes
redondeados y etiquetas para diferenciar perdidos, encontrados y puntajes.
