package com.example.mcmovilcare.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SesionManager {
    private val _sesionExpirada = MutableStateFlow(false)
    val sesionExpirada: StateFlow<Boolean> = _sesionExpirada.asStateFlow()

    fun notificarSesionExpirada() {
        _sesionExpirada.value = true
    }

    fun consumirEvento() {
        _sesionExpirada.value = false
    }
}
