package com.example.uptencuentra.domain

import com.example.uptencuentra.domain.service.AccesosDemostracion
import org.junit.Assert.*
import org.junit.Test

class AccesosDemostracionTest {
    @Test fun resuelveLosTresAliasSinInventarCredenciales() {
        assertEquals("upt-ia-perdidas-1796367213667@example.com", AccesosDemostracion.resolver(" perdida "))
        assertEquals("upt-ia-hallazgos-1796367213667@example.com", AccesosDemostracion.resolver("ENCONTRAR"))
        assertEquals("admin.demo.uptencuentra@example.com", AccesosDemostracion.resolver("Admin"))
    }
    @Test fun conservaElAccesoNormalPorCorreo() {
        assertEquals("alumno@upt.pe", AccesosDemostracion.resolver(" Alumno@UPT.pe "))
        assertEquals("desconocido", AccesosDemostracion.resolver("desconocido"))
    }
    @Test fun nombreDeExposicionNoCambiaOtrosUsuarios() {
        assertEquals("perdida", AccesosDemostracion.nombreVisible("upt-ia-perdidas-1796367213667@example.com"))
        assertEquals("admin", AccesosDemostracion.nombreVisible("admin.demo.uptencuentra@example.com"))
        assertEquals("alumno@upt.pe", AccesosDemostracion.nombreVisible("alumno@upt.pe"))
    }
}
