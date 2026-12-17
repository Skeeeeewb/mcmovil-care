package com.example.mcmovilcare.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcmovilcare.model.Equipo
import com.example.mcmovilcare.repository.EquipoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class GestionEquiposUiState(
    val equipos: List<Equipo> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)

class GestionEquiposViewModel(
    private val repository: EquipoRepository = EquipoRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(GestionEquiposUiState(cargando = true))
    val uiState: StateFlow<GestionEquiposUiState> = _uiState.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.observarEquipos().collect { equipos ->
                _uiState.update { it.copy(equipos = equipos, cargando = false) }
            }
        }
    }

    fun guardar(id: Int?, nombre: String, marca: String, modelo: String, estado: String) = ejecutar {
        val equipo = Equipo(id ?: 0, nombre.trim(), marca.trim(), modelo.trim(), estado.trim())
        if (id == null) repository.crear(equipo) else repository.actualizar(equipo)
        _uiState.update { it.copy(mensaje = if (id == null) "Equipo creado" else "Equipo actualizado") }
        cargar()
    }

    fun eliminar(id: Int) = ejecutar {
        repository.eliminar(id)
        _uiState.update { it.copy(mensaje = "Equipo eliminado") }
        cargar()
    }

    fun limpiarMensaje() { _uiState.update { it.copy(mensaje = null, error = null) } }

    private fun ejecutar(bloque: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, mensaje = null) }
            try { bloque() } catch (e: HttpException) {
                val msg = when (e.code()) {
                    400 -> "Datos inválidos. Revisa los campos."
                    401 -> "Sesión inválida. Vuelve a iniciar sesión."
                    403 -> "No tienes permisos para esta acción."
                    else -> "Error del servidor (${e.code()})."
                }
                _uiState.update { it.copy(cargando = false, error = msg) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = "No se pudo conectar con el servidor.") }
            }
        }
    }
}
