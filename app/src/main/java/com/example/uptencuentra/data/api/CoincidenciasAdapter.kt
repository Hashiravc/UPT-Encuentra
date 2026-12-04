package com.example.uptencuentra.data.api

import com.example.uptencuentra.data.model.BuscarCoincidenciasRequest
import com.example.uptencuentra.data.model.CoincidenciaDto
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import javax.inject.Inject

class CoincidenciasAdapter @Inject constructor(private val api: SupabaseApi) {
    suspend fun buscar(token: String, perdida: String): List<CoincidenciaDto> {
        val datos = BuscarCoincidenciasRequest(perdida)
        val lista = try {
            api.buscarCoincidenciasIA("Bearer $token", datos)
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (error: HttpException) {
            // Si IA no esta desplegada/disponible, las reglas mantienen el flujo.
            // No ocultar errores de sesion, permisos o limite de solicitudes.
            if (error.code() !in listOf(404, 502, 503, 504)) throw error
            api.buscarCoincidencias("Bearer $token", datos)
        }
        check(lista.all { it.perdidaId == perdida && it.puntaje in 0..100 })
        return lista.distinctBy { it.id }.sortedByDescending { it.puntaje }.take(5)
    }
}
