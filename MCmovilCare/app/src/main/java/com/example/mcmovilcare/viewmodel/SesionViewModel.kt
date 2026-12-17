package com.example.mcmovilcare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcmovilcare.model.SesionUsuario
import com.example.mcmovilcare.repository.AuthRepository
import com.example.mcmovilcare.repository.SesionLocalRepository
import com.example.mcmovilcare.repository.SesionManager
import kotlin.jvm.JvmOverloads
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class SesionUiState(
    val sesion: SesionUsuario? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null,
    val codigoDemo: String? = null
)

class SesionViewModel @JvmOverloads constructor(
    application: Application,
    private val repo: AuthRepository = AuthRepository(sesionLocal = SesionLocalRepository(application))
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(SesionUiState(sesion = repo.sesionActual()))
    val uiState: StateFlow<SesionUiState> = _uiState.asStateFlow()

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensaje = null, error = null, codigoDemo = null) }
    }

    fun login(email: String, password: String) = ejecutar {
        val sesion = repo.login(email, password)
        _uiState.update { SesionUiState(sesion = sesion, mensaje = "Sesión iniciada") }
    }

    fun registrar(nombre: String, email: String, password: String) = ejecutar {
        val sesion = repo.registrar(nombre, email, password)
        _uiState.update { SesionUiState(sesion = sesion, mensaje = "Cuenta creada") }
    }

    fun recuperar(email: String) = ejecutar {
        val respuesta = repo.recuperar(email)
        _uiState.update { it.copy(cargando = false, mensaje = respuesta.mensaje, codigoDemo = respuesta.codigoDemo, error = null) }
    }

    fun restablecer(email: String, codigo: String, nuevaPassword: String) = ejecutar {
        val respuesta = repo.restablecer(email, codigo, nuevaPassword)
        _uiState.update { it.copy(cargando = false, mensaje = respuesta.mensaje, error = null, codigoDemo = null) }
    }

    fun actualizarPerfil(nombre: String, email: String) = ejecutar {
        repo.actualizarPerfil(nombre, email)
        _uiState.update { it.copy(cargando = false, sesion = repo.sesionActual(), mensaje = "Perfil actualizado", error = null) }
    }

    fun logout() = ejecutar {
        repo.logout()
        _uiState.update { SesionUiState(mensaje = "Sesión cerrada") }
    }

    fun sesionExpirada() {
        repo.limpiarSesionLocal()
        SesionManager.consumirEvento()
        _uiState.update { SesionUiState(error = "La sesión expiró. Inicia sesión nuevamente.") }
    }

    private fun ejecutar(bloque: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, mensaje = null) }
            try {
                bloque()
            } catch (e: HttpException) {
                val mensaje = when (e.code()) {
                    400 -> "Datos inválidos. Revisa el formulario."
                    401 -> "Credenciales o sesión inválidas."
                    403 -> "No tienes permisos para esta acción."
                    404 -> "No se encontró la información solicitada."
                    else -> "Error del servidor (${e.code()})."
                }
                _uiState.update { it.copy(cargando = false, error = mensaje) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = "No se pudo conectar con el servidor.") }
            }
        }
    }
}
