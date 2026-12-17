package com.example.mcmovilcare.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcmovilcare.model.Atencion
import com.example.mcmovilcare.model.Equipo
import com.example.mcmovilcare.repository.AtencionRepository
import com.example.mcmovilcare.repository.EquipoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AtencionesUiState(
    val atenciones: List<Atencion> = emptyList(),
    val equipos: List<Equipo> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)

class AtencionesViewModel(
    private val repository: AtencionRepository = AtencionRepository(),
    private val equipoRepository: EquipoRepository = EquipoRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AtencionesUiState(cargando = true))
    val uiState: StateFlow<AtencionesUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            runCatching {
                val equipos = runCatching { equipoRepository.listar() }.getOrDefault(emptyList())
                val atenciones = repository.listar()
                atenciones to equipos
            }
                .onSuccess { (atenciones, equipos) -> _uiState.update { it.copy(atenciones = atenciones, equipos = equipos, cargando = false) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar atenciones") } }
        }
    }

    fun guardar(id: Int?, equipoId: String, diagnostico: String, cotizacion: String, estado: String) = ejecutar {
        val equipo = equipoId.toIntOrNull() ?: throw IllegalArgumentException("Selecciona un equipo")
        val monto = cotizacion.toIntOrNull() ?: throw IllegalArgumentException("Cotización inválida")
        if (diagnostico.isBlank()) throw IllegalArgumentException("Diagnóstico requerido")
        if (estado.isBlank()) throw IllegalArgumentException("Estado requerido")
        val atencion = Atencion(id = id ?: 0, equipoId = equipo, estado = estado, diagnostico = diagnostico.trim(), cotizacion = monto)
        if (id == null) repository.crear(atencion) else repository.actualizar(atencion)
        cargarInterno()
        "Atención guardada"
    }

    fun eliminar(id: Int) = ejecutar {
        repository.eliminar(id)
        cargarInterno()
        "Atención eliminada"
    }

    fun limpiarMensaje() { _uiState.update { it.copy(mensaje = null, error = null) } }

    private fun ejecutar(bloque: suspend () -> String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null, error = null) }
            runCatching { bloque() }
                .onSuccess { msg -> _uiState.update { it.copy(cargando = false, mensaje = msg) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message ?: "Error al procesar atención") } }
        }
    }

    private suspend fun cargarInterno() {
        val equipos = runCatching { equipoRepository.listar() }.getOrDefault(_uiState.value.equipos)
        val atenciones = repository.listar()
        _uiState.update { it.copy(atenciones = atenciones, equipos = equipos, cargando = false) }
    }
}
