# Camara y notificaciones

Los permisos pertenecen al sistema Android. Se declaran en AndroidManifest.xml y
se solicitan desde Compose con ActivityResultContracts.RequestPermission.
No se piden al abrir la app: cada solicitud nace de una accion del usuario.

## Camara

- Permiso CAMERA solicitado al pulsar "Tomar foto con la camara" en un hallazgo.
- Vista previa integrada mediante CameraX y captura JPEG; no se graba audio.
- Al cerrar la vista se liberan sus casos de uso. Se usa la camara trasera o,
  si no existe, la frontal; sin hardware se muestra un error y queda la galeria.
- Si se deniega, el usuario puede continuar con la galeria o abrir Ajustes.
- La captura temporal solo se acepta desde la carpeta privada de cache, se
  corrige su orientacion, se reduce y se eliminan metadatos antes de guardarla.
- El temporal se elimina tras importarlo. La foto entra en el mismo formulario,
  persistencia privada y sincronizacion que las fotos seleccionadas.
- Elegir desde la galeria no pide acceso general al almacenamiento.

## Notificaciones

- POST_NOTIFICATIONS se solicita en Android 13 o posterior al pulsar "Activar
  notificaciones" en Inicio. En versiones anteriores se comprueba la configuracion
  del sistema sin lanzar un permiso inexistente.
- El canal "Posibles coincidencias" permite controlar sonido y avisos desde Android.
- Se puede desactivar la funcion, revisar Ajustes y enviar una prueba claramente
  identificada como tal. La demostracion solo tiene el aviso de prueba.
- La preferencia se conserva por cuenta. No se publican avisos si falta permiso,
  si el canal esta deshabilitado o si el usuario desactivo la funcion.
- Una busqueda manual con candidatos nuevos puede emitir un aviso. Los mismos
  identificadores no se notifican de nuevo, aunque se reinicie la app.
- SyncWorker revisa como maximo una perdida activa por ejecucion, por turnos y
  con un intervalo minimo de 15 minutos entre revisiones exitosas. Reutiliza los
  embeddings de Supabase y solo funciona para cuentas reales con alertas activas.
- Android puede retrasar el trabajo por bateria, red o cierre forzado. No es push
  instantaneo ni hay promesa de revision de todas las perdidas cada 15 minutos.
- El aviso no incluye descripciones, fotos o pruebas particulares. Al pulsarlo,
  abre las coincidencias solo si la sesion corresponde a la cuenta destinataria.
  Si falta sesion se espera al inicio de sesion; otra cuenta descarta ese destino.
- Al cerrar sesion se cancelan los trabajos de sincronizacion y los avisos visibles.

## Archivos para explicar en clase

| Responsabilidad | Archivo |
|---|---|
| Declaraciones de permisos y hardware opcional | app/src/main/AndroidManifest.xml |
| Solicitud CAMERA, vista previa y captura | ui/components/CamaraReporte.kt |
| Importacion, orientacion y limpieza de la foto | data/photos/AlmacenFotos.kt |
| Solicitud POST_NOTIFICATIONS, rechazo y ajustes | ui/components/AjustesNotificaciones.kt |
| Canal, preferencia, deduplicacion y PendingIntent | data/notifications/CentroNotificaciones.kt |
| Revision periodica por cuenta | data/notifications/RevisorAlertas.kt y data/sync/SyncWorker.kt |
| Apertura segura del destino | MainActivity.kt y navigation/AppNavigation.kt |

Para demostrar: entrar sin internet, abrir un hallazgo y negar/permitir la camara;
capturar una foto y comprobar la vista previa del formulario. Desde Inicio, activar
notificaciones y enviar el aviso de prueba. Ninguno de estos pasos necesita
publicar datos reales ni consumir OpenAI.

Validacion realizada: 39 pruebas unitarias y lint correctos. En el emulador se
rechazo y concedio cada permiso, se capturo una imagen con CameraX y se comprobo
su importacion en el formulario. Android publico el aviso de prueba y un aviso
de coincidencia para la cuenta de pruebas. No se guardo un reporte ficticio nuevo
durante la prueba manual de camara.
