package com.example.mcmovilcare.repository

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SesionManagerTest {
    @Test
    fun notificaYConsumeSesionExpirada() {
        SesionManager.consumirEvento()
        assertFalse(SesionManager.sesionExpirada.value)

        SesionManager.notificarSesionExpirada()
        assertTrue(SesionManager.sesionExpirada.value)

        SesionManager.consumirEvento()
        assertFalse(SesionManager.sesionExpirada.value)
    }
}
