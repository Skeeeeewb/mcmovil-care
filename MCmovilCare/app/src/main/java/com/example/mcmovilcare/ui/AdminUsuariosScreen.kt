package com.example.mcmovilcare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mcmovilcare.viewmodel.AdminUsuariosUiState

@Composable
fun AdminUsuariosScreen(
    uiState: AdminUsuariosUiState,
    onCambiarRol: (Long, String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val roles = listOf("CLIENTE", "TECNICO", "SUPERVISOR", "ADMIN")
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Gestión de usuarios", style = MaterialTheme.typography.headlineMedium) }
        item { Text("Solo ADMIN puede cambiar roles.") }
        if (uiState.error != null) item { Text(uiState.error, color = MaterialTheme.colorScheme.error) }
        if (uiState.mensaje != null) item { Text(uiState.mensaje, color = MaterialTheme.colorScheme.primary) }
        items(uiState.usuarios, key = { it.id }) { usuario ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${usuario.nombre} (${usuario.email})")
                    Text("Rol actual: ${usuario.rol}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        roles.forEach { rol ->
                            OutlinedButton(onClick = { onCambiarRol(usuario.id, rol) }, enabled = !uiState.cargando) {
                                Text(rol.take(3))
                            }
                        }
                    }
                }
            }
        }
        item { OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") } }
    }
}
