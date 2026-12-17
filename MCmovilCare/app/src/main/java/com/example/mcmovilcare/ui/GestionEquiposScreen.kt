package com.example.mcmovilcare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.example.mcmovilcare.model.Equipo
import com.example.mcmovilcare.viewmodel.GestionEquiposUiState

@Composable
fun GestionEquiposScreen(
    uiState: GestionEquiposUiState,
    onGuardar: (Int?, String, String, String, String) -> Unit,
    onEliminar: (Int) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editandoId by remember { mutableStateOf<Int?>(null) }
    var nombre by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("") }

    fun cargarFormulario(e: Equipo?) {
        editandoId = e?.id
        nombre = e?.nombre ?: ""
        marca = e?.marca ?: ""
        modelo = e?.modelo ?: ""
        estado = e?.estado ?: ""
    }

    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Gestión de equipos", style = MaterialTheme.typography.headlineMedium) }
        item { Text(if (editandoId == null) "Nuevo equipo" else "Editando equipo #$editandoId") }
        item { OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(marca, { marca = it }, label = { Text("Marca") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(modelo, { modelo = it }, label = { Text("Modelo") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(estado, { estado = it }, label = { Text("Estado") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onGuardar(editandoId, nombre, marca, modelo, estado); cargarFormulario(null) }, enabled = !uiState.cargando) {
                    Text(if (editandoId == null) "Crear" else "Actualizar")
                }
                OutlinedButton(onClick = { cargarFormulario(null) }) { Text("Limpiar") }
            }
        }
        if (uiState.error != null) item { Text(uiState.error, color = MaterialTheme.colorScheme.error) }
        if (uiState.mensaje != null) item { Text(uiState.mensaje, color = MaterialTheme.colorScheme.primary) }
        item { Text("Equipos registrados", style = MaterialTheme.typography.titleMedium) }
        items(uiState.equipos, key = { it.id }) { equipo ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${equipo.nombre} (${equipo.marca} ${equipo.modelo})")
                    Text("Estado: ${equipo.estado}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { cargarFormulario(equipo) }) { Text("Editar") }
                        OutlinedButton(onClick = { onEliminar(equipo.id) }) { Text("Eliminar") }
                    }
                }
            }
        }
        item { OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") } }
    }
}
