package com.example.uptencuentra.data.notifications

import com.example.uptencuentra.data.local.AppDatabase
import com.example.uptencuentra.data.repository.RecuperacionRepository
import com.example.uptencuentra.domain.repository.SesionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class RevisorAlertas @Inject constructor(private val database: AppDatabase,
    private val coincidencias: RecuperacionRepository, private val centro: CentroNotificaciones,
    private val sesion: SesionRepository) {
    suspend fun revisar(cuenta: String) {
        if (cuenta.isBlank() || sesion.usuario.value?.id != cuenta || !centro.habilitadas(cuenta) ||
            !centro.tienePermiso() || !centro.correspondeRevision(cuenta)) return
        val perdidas = database.reporteDao().observarReportes(cuenta).first()
            .filter { it.tipo == "PERDIDO" && it.estado == "ACTIVO" }.sortedBy { it.id }
        if (perdidas.isEmpty()) return
        val indice = Math.floorMod(centro.siguiente(cuenta), perdidas.size)
        try {
            coincidencias.buscar(perdidas[indice].id)
            centro.revisionCompletada(cuenta, (indice + 1) % perdidas.size)
        } catch (cancelacion: CancellationException) { throw cancelacion
        } catch (_: Exception) { /* Un fallo de alertas no revierte una sincronizacion correcta. */ }
    }
}
