package com.example.uptencuentra.data

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import com.example.uptencuentra.data.notifications.CentroNotificaciones
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class CentroNotificacionesTest {
    private lateinit var centro: CentroNotificaciones
    private lateinit var context: Context
    private lateinit var manager: NotificationManager
    @Before fun preparar() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("alertas_coincidencias", Context.MODE_PRIVATE).edit().clear().commit()
        manager = requireNotNull(context.getSystemService(NotificationManager::class.java))
        manager.cancelAll()
        shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        centro = CentroNotificaciones(context)
    }
    @Test fun permisoDenegadoNoPublicaNiDescartaUnaCoincidencia() {
        centro.activar("cuenta", true)
        assertFalse(centro.nuevas("cuenta", "perdida", listOf("c1")))
        assertEquals(0, shadowOf(manager).allNotifications.size)
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(centro.nuevas("cuenta", "perdida", listOf("c1")))
    }
    @Test fun noRepiteCandidatosYElDestinoPerteneceALaCuenta() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        centro.activar("cuenta-a", true)
        assertTrue(centro.nuevas("cuenta-a", "perdida-a", listOf("c1")))
        assertFalse(centro.nuevas("cuenta-a", "perdida-a", listOf("c1")))
        val aviso = shadowOf(manager).allNotifications.single()
        val intent = shadowOf(aviso.contentIntent).savedIntent
        assertEquals("cuenta-a", intent.getStringExtra(CentroNotificaciones.CUENTA))
        assertEquals("perdida-a", intent.getStringExtra(CentroNotificaciones.PERDIDA))
        assertEquals(Notification.VISIBILITY_PRIVATE, aviso.visibility)
        assertFalse(aviso.extras.getString(Notification.EXTRA_TEXT).orEmpty().contains("c1"))
        assertTrue(centro.nuevas("cuenta-a", "perdida-a", listOf("c1", "c2")))
        assertFalse(centro.nuevas("cuenta-b", "perdida-a", listOf("c1")))
    }
    @Test fun desactivarLimpiaLosAvisosYElAvisoDePruebaEsExplicito() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        centro.activar("cuenta", true)
        assertTrue(centro.prueba("cuenta"))
        assertTrue(shadowOf(manager).allNotifications.single().extras
            .getString(Notification.EXTRA_TEXT).orEmpty().contains("no representa una coincidencia real"))
        centro.activar("cuenta", false)
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
        assertFalse(centro.prueba("cuenta"))
    }
    @Test fun conservaPreferenciasSinRevisarAntesDelIntervalo() {
        centro.activar("cuenta", true)
        centro.revisionCompletada("cuenta", 2)
        val recreado = CentroNotificaciones(context)
        assertTrue(recreado.habilitadas("cuenta"))
        assertFalse(recreado.correspondeRevision("cuenta"))
        assertEquals(2, recreado.siguiente("cuenta"))
    }
}
