package com.example.uptencuentra.domain.service

import java.util.Locale

// Alias de las cuentas de exposicion. La contraseña se valida siempre en Supabase.
object AccesosDemostracion {
    private val correos = mapOf(
        "perdida" to "upt-ia-perdidas-1796367213667@example.com",
        "encontrar" to "upt-ia-hallazgos-1796367213667@example.com",
        "admin" to "admin.demo.uptencuentra@example.com"
    )

    fun resolver(usuario: String): String {
        val normalizado = usuario.trim().lowercase(Locale.ROOT)
        return correos[normalizado] ?: normalizado
    }

    fun nombreVisible(correo: String): String = correos.entries.firstOrNull {
        it.value == correo.trim().lowercase(Locale.ROOT)
    }?.key ?: correo
}
