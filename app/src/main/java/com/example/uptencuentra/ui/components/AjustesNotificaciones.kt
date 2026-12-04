package com.example.uptencuentra.ui.components

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.uptencuentra.data.notifications.CentroNotificaciones

@Composable
fun AjustesNotificaciones(activas: Boolean, demostracion: Boolean, onActivar: () -> Unit,
    onDesactivar: () -> Unit, onPrueba: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    fun permitido(): Boolean = (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context,
        Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
        requireNotNull(context.getSystemService(NotificationManager::class.java)).let {
            it.areNotificationsEnabled() && it.getNotificationChannel(CentroNotificaciones.CANAL)?.importance != NotificationManager.IMPORTANCE_NONE
        }
    var permiso by remember { mutableStateOf(permitido()) }
    var denegado by rememberSaveable { mutableStateOf(false) }
    val activar by rememberUpdatedState(onActivar)
    val solicitud = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        permiso = permitido(); denegado = !concedido
        if (concedido) activar()
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) permiso = permitido()
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Alertas de coincidencias", style = MaterialTheme.typography.titleMedium)
            Text(if (demostracion) "Puedes probar una notificación. La demostración no consulta coincidencias en internet."
                else "Recibe avisos de nuevos candidatos. La revisión es periódica y Android puede retrasarla.",
                style = MaterialTheme.typography.bodySmall)
            if (activas && permiso) {
                Text("Alertas activadas", color = MaterialTheme.colorScheme.primary)
                OutlinedButton(onClick = onPrueba) { Text("Enviar notificación de prueba") }
                TextButton(onClick = onDesactivar) { Text("Desactivar alertas") }
            } else {
                OutlinedButton(onClick = {
                    when {
                        permitido() -> { permiso = true; denegado = false; onActivar() }
                        Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context,
                            Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED ->
                            solicitud.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else -> context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                    }
                }) { Text("Activar notificaciones") }
                if (denegado || (activas && !permiso)) {
                    Text("Las notificaciones no están permitidas. Puedes seguir usando la app y revisar las coincidencias manualmente.",
                        style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }) { Text("Abrir ajustes de notificaciones") }
                }
            }
        }
    }
}
