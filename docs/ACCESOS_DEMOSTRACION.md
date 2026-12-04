# Usuarios de demostracion

El formulario de ingreso admite `perdida`, `encontrar` y `admin`, ademas del
correo electronico habitual. Los alias corresponden a cuentas reales de Supabase;
no omiten la autenticacion ni conceden roles desde Android.

| Usuario | Uso |
|---|---|
| perdida | Consultar las tres perdidas de prueba y solicitar recuperacion |
| encontrar | Consultar los siete hallazgos de prueba |
| admin | Rol encargado: recibir objetos, revisar solicitudes y registrar entregas |

La contraseña compartida de exposicion se configuro en Supabase a peticion del
usuario y se conserva unicamente en `server/.test-accounts.json`, excluido de Git.
No se incluye una contraseña en Kotlin ni en este documento.

Los reportes conservan sus identificadores y propietarios originales. El cambio
de contraseña no crea duplicados ni mueve reportes entre cuentas. El usuario
admin se creo como cuenta separada y su rol fue autorizado expresamente.

Se debe instalar o ejecutar el APK actualizado para ingresar con alias. Las
versiones anteriores siguen exigiendo los correos de las cuentas. El registro
de nuevos usuarios continua solicitando correo; los tres alias son de exposicion.
