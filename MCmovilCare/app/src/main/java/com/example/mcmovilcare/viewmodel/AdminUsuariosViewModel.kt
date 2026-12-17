package com.example.mcmovilcare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcmovilcare.model.UsuarioDto
import com.example.mcmovilcare.repository.AuthRepository
import com.example.mcmovilcare.repository.SesionLocalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class AdminUsuariosUiState(
    val usuarios: List<UsuarioDto> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)

class AdminUsuariosViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AuthRepository(sesionLocal = SesionLocalRepository(application))
    private val _uiState = MutableStateFlow(AdminUsuariosUiState(cargando = true))
    val uiState: StateFlow<AdminUsuariosUiState> = _uiState.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(usuarios = repo.listarUsuarios(), cargando = false) }
            } catch (e: Exception) { manejarError(e) }
        }
    }

    fun cambiarRol(id: Long, rol: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, mensaje = null) }
            try {
                repo.cambiarRol(id, rol)
                _uiState.update { it.copy(cargando = false, mensaje = "Rol actualizado") }
                cargar()
            } catch (e: Exception) { manejarError(e) }
        }
    }

    private fun manejarError(e: Exception) {
        val msg = when (e) {
            is HttpException -> when (e.code()) {
                401 -> "Sesión inválida."
                403 -> "Solo ADMIN puede gestionar usuarios."
                else -> "Error del servidor (${e.code()})."
            }
            else -> "No se pudo conectar con el servidor."
        }
        _uiState.update { it.copy(cargando = false, error = msg) }
    }
}
