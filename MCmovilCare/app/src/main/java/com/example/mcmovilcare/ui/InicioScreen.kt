package com.example.mcmovilcare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun InicioScreen(
    nombreUsuario: String,
    rol: String,
    onEquiposClick: () -> Unit,
    onAtencionesClick: () -> Unit,
    onGestionEquiposClick: () -> Unit,
    onGestionUsuariosClick: () -> Unit,
    onPerfilClick: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esAdmin = rol == "ADMIN"
    val esSupervisor = rol == "SUPERVISOR"
    val puedeGestionOperativa = rol == "ADMIN" || rol == "SUPERVISOR" || rol == "TECNICO"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "MCmovil Care", style = MaterialTheme.typography.headlineMedium)
        Text("Hola, $nombreUsuario ($rol)")
        Text("Selecciona una opción")

        Button(onClick = onEquiposClick, modifier = Modifier.fillMaxWidth()) { Text("Mis equipos") }
        Button(onClick = onAtencionesClick, modifier = Modifier.fillMaxWidth()) { Text("Mis atenciones") }

        if (puedeGestionOperativa) {
            Text("Acceso operativo: puedes revisar y gestionar atenciones según tu rol.")
        }
        if (esSupervisor || esAdmin) {
            Button(onClick = onGestionEquiposClick, modifier = Modifier.fillMaxWidth()) { Text("Gestionar equipos (CRUD)") }
            Text("Acceso supervisor/admin: puedes gestionar información operativa del taller.")
        }
        if (esAdmin) {
            Button(onClick = onGestionUsuariosClick, modifier = Modifier.fillMaxWidth()) { Text("Gestionar usuarios y roles") }
            Text("Acceso admin: control total de usuarios y mantenimiento.")
        }

        OutlinedButton(onClick = onPerfilClick, modifier = Modifier.fillMaxWidth()) { Text("Mi perfil") }
        OutlinedButton(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
    }
}
