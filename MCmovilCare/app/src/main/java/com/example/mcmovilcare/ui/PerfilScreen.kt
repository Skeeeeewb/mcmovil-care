package com.example.mcmovilcare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mcmovilcare.model.SesionUsuario

@Composable
fun PerfilScreen(
    sesion: SesionUsuario,
    cargando: Boolean,
    error: String?,
    mensaje: String?,
    onGuardar: (String, String) -> Unit,
    onCerrarSesion: () -> Unit,
    onVolver: () -> Unit
) {
    var nombre by remember(sesion.nombre) { mutableStateOf(sesion.nombre) }
    var email by remember(sesion.email) { mutableStateOf(sesion.email) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        Text("Rol: ${sesion.rol}", style = MaterialTheme.typography.bodyLarge)
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(email, { email = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        if (mensaje != null) Text(mensaje, color = MaterialTheme.colorScheme.primary)
        Button(onClick = { onGuardar(nombre, email) }, enabled = !cargando, modifier = Modifier.fillMaxWidth()) { Text("Guardar cambios") }
        OutlinedButton(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}
