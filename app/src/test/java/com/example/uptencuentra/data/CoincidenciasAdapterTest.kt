package com.example.uptencuentra.data

import com.example.uptencuentra.data.api.CoincidenciasAdapter
import com.example.uptencuentra.data.api.SupabaseApi
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CoincidenciasAdapterTest {
    private lateinit var server: MockWebServer
    private lateinit var adapter: CoincidenciasAdapter
    @Before fun preparar() {
        server = MockWebServer(); server.start()
        adapter = CoincidenciasAdapter(Retrofit.Builder().baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create(Gson())).build().create(SupabaseApi::class.java))
    }
    @After fun cerrar() { server.shutdown() }
    private fun fila(perdida: String = "perdida-1") = """[{"id":"c-1","perdida_id":"$perdida","categoria":"Billetera","zona":"Lab-A","fecha_evento":"2026-12-01","puntaje":82,"motivos":["Ordenado con IA por similitud semántica"]}]"""

    @Test fun usaFuncionIAConSesionYSoloIdentificador() = runBlocking {
        server.enqueue(MockResponse().setBody(fila()))
        assertEquals(82, adapter.buscar("sesion", "perdida-1").single().puntaje)
        val req = server.takeRequest()
        assertEquals("/functions/v1/coincidencias-ia", req.path)
        assertEquals("Bearer sesion", req.getHeader("Authorization"))
        assertEquals("""{"perdida_id":"perdida-1"}""", req.body.readUtf8())
    }
    @Test fun proveedorCaidoUsaReglasSinInventarResultadosIA() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(503))
        server.enqueue(MockResponse().setBody("[]"))
        assertTrue(adapter.buscar("sesion", "perdida-1").isEmpty())
        server.takeRequest()
        assertEquals("/rest/v1/rpc/buscar_coincidencias", server.takeRequest().path)
    }
    @Test fun sesionInvalidaNoSeOcultaConReglas() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401))
        try { adapter.buscar("vencida", "perdida-1"); fail("Debia rechazar la sesion") }
        catch (error: HttpException) { assertEquals(401, error.code()) }
        assertEquals(1, server.requestCount)
    }
    @Test fun rechazaResultadosDeOtraPerdida() = runBlocking {
        server.enqueue(MockResponse().setBody(fila("otro-reporte")))
        try { adapter.buscar("sesion", "perdida-1"); fail("Debia rechazar el resultado") }
        catch (_: IllegalStateException) { }
    }
}
