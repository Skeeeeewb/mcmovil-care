package com.example.mcmovilcare.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mcmovilcare.model.Atencion
import com.example.mcmovilcare.viewmodel.AtencionesUiState

@Composable
fun AtencionesScreen(
    uiState: AtencionesUiState,
    puedeGestionar: Boolean = false,
    puedeEliminar: Boolean = false,
    onGuardar: (Int?, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onEliminar: (Int) -> Unit = {},
    onAtencionClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var editandoId by remember { mutableStateOf<Int?>(null) }
    var equipoId by remember { mutableStateOf("") }
    var diagnostico by remember { mutableStateOf("") }
    var cotizacion by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("En diagnóstico") }

    fun limpiar() {
        editandoId = null; equipoId = ""; diagnostico = ""; cotizacion = ""; estado = "En diagnóstico"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Atenciones",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        if (puedeGestionar) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (editandoId == null) "Nueva atención" else "Editar atención #$" + "{editandoId}", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(value = equipoId, onValueChange = { equipoId = it }, label = { Text("Equipo ID") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = diagnostico, onValueChange = { diagnostico = it }, label = { Text("Diagnóstico") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = cotizacion, onValueChange = { cotizacion = it }, label = { Text("Cotización") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = estado, onValueChange = { estado = it }, label = { Text("Estado") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = { onGuardar(editandoId, equipoId, diagnostico, cotizacion, estado); limpiar() }, enabled = !uiState.cargando, modifier = Modifier.fillMaxWidth()) {
                            Text(if (editandoId == null) "Crear atención" else "Actualizar atención")
                        }
                        if (editandoId != null) {
                            OutlinedButton(onClick = { limpiar() }, modifier = Modifier.fillMaxWidth()) { Text("Cancelar edición") }
                        }
                    }
                }
            }
        }

        item {
            when {
                uiState.cargando -> Text("Cargando...")
                uiState.error != null -> Text(uiState.error, color = MaterialTheme.colorScheme.error)
                uiState.mensaje != null -> Text(uiState.mensaje, color = MaterialTheme.colorScheme.primary)
            }
        }

        items(uiState.atenciones, key = { atencion -> atencion.id }) { atencion ->
            TarjetaAtencion(
                atencion = atencion,
                puedeGestionar = puedeGestionar,
                puedeEliminar = puedeEliminar,
                onClick = { onAtencionClick(atencion.id) },
                onEditar = {
                    editandoId = atencion.id
                    equipoId = atencion.equipoId.toString()
                    diagnostico = atencion.diagnostico
                    cotizacion = atencion.cotizacion.toString()
                    estado = atencion.estado
                },
                onEliminar = { onEliminar(atencion.id) }
            )
        }
    }
}

@Composable
private fun TarjetaAtencion(
    atencion: Atencion,
    puedeGestionar: Boolean,
    puedeEliminar: Boolean,
    onClick: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Atención Nº $" + "{atencion.id}",
                style = MaterialTheme.typography.titleMedium
            )

            Text(text = "Equipo ID: $" + "{atencion.equipoId}")
            Text(text = "Estado: $" + "{atencion.estado}")
            Text(text = "Diagnóstico: $" + "{atencion.diagnostico}")
            Text(text = "Cotización: \$" + "{atencion.cotizacion}")
            if (puedeGestionar || puedeEliminar) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (puedeGestionar) OutlinedButton(onClick = onEditar) { Text("Editar") }
                    if (puedeEliminar) OutlinedButton(onClick = onEliminar) { Text("Eliminar") }
                }
            }
        }
    }
}
