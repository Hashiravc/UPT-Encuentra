package com.example.uptencuentra.data.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.uptencuentra.MainActivity
import com.example.uptencuentra.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CentroNotificaciones @Inject constructor(@ApplicationContext private val context: Context) {
    private val ajustes = context.getSharedPreferences("alertas_coincidencias", Context.MODE_PRIVATE)
    private val manager get() = requireNotNull(context.getSystemService(NotificationManager::class.java))
    private fun clave(cuenta: String) = if (cuenta.isBlank()) "demostracion" else cuenta

    fun tienePermiso(): Boolean {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        return manager.areNotificationsEnabled() && manager.getNotificationChannel(CANAL)?.importance != NotificationManager.IMPORTANCE_NONE
    }
    fun habilitadas(cuenta: String) = ajustes.getBoolean("habilitadas-${clave(cuenta)}", false)
    fun activar(cuenta: String, valor: Boolean) {
        ajustes.edit().putBoolean("habilitadas-${clave(cuenta)}", valor).apply()
        if (valor) crearCanal() else manager.cancelAll()
    }
    private fun crearCanal() {
        manager.createNotificationChannel(NotificationChannel(CANAL, "Posibles coincidencias", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Avisos de nuevos candidatos para tus objetos perdidos"
            lockscreenVisibility = Notification.VISIBILITY_PRIVATE
        })
    }

    // Se marca como avisado solo despues de publicar; un permiso denegado no pierde el aviso.
    @Synchronized fun nuevas(cuenta: String, perdida: String, candidatos: List<String>): Boolean {
        if (cuenta.isBlank() || !habilitadas(cuenta) || !tienePermiso()) return false
        val llave = "avisadas-$cuenta-$perdida"
        val anteriores = ajustes.getStringSet(llave, emptySet()).orEmpty()
        val nuevos = candidatos.toSet() - anteriores
        if (nuevos.isEmpty()) return false
        val enviado = publicar("$cuenta:$perdida", "Nuevas posibles coincidencias",
            "Hay nuevos candidatos para un objeto que reportaste. Abre la app para revisarlos.", cuenta, perdida)
        if (enviado) ajustes.edit().putStringSet(llave, (anteriores + nuevos).toList().takeLast(2000).toSet()).apply()
        return enviado
    }
    fun prueba(cuenta: String): Boolean = habilitadas(cuenta) && tienePermiso() && publicar("prueba",
        "Notificación de prueba", "Las alertas están habilitadas. Este aviso no representa una coincidencia real.")

    private fun publicar(tag: String, titulo: String, texto: String, cuenta: String? = null, perdida: String? = null): Boolean {
        crearCanal()
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            data = Uri.parse("uptencuentra://alerta/${Uri.encode(tag)}")
            if (cuenta != null && perdida != null) {
                putExtra(CUENTA, cuenta); putExtra(PERDIDA, perdida)
            }
        }
        val pendiente = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val aviso = Notification.Builder(context, CANAL).setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(titulo).setContentText(texto).setStyle(Notification.BigTextStyle().bigText(texto))
            .setContentIntent(pendiente).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).build()
        return try { manager.notify(tag, 0, aviso); true } catch (_: SecurityException) { false }
    }

    // Una perdida por revision reduce consultas y consumo. Las siguientes se turnan.
    fun correspondeRevision(cuenta: String, ahora: Long = System.currentTimeMillis()): Boolean =
        ahora - ajustes.getLong("ultima-$cuenta", 0) >= 15 * 60_000L
    fun siguiente(cuenta: String) = ajustes.getInt("siguiente-$cuenta", 0)
    fun revisionCompletada(cuenta: String, siguiente: Int) {
        ajustes.edit().putLong("ultima-$cuenta", System.currentTimeMillis()).putInt("siguiente-$cuenta", siguiente).apply()
    }
    fun limpiarAvisos() = manager.cancelAll()
    companion object {
        const val CANAL = "coincidencias"
        const val CUENTA = "cuentaNotificacion"
        const val PERDIDA = "perdidaNotificacion"
    }
}
