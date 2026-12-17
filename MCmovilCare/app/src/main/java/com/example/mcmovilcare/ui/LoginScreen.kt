package com.example.mcmovilcare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private val CUENTAS_PRUEBA = listOf(
    Triple("Admin", "admin@mcmovil.cl", "Admin123"),
    Triple("Supervisor", "supervisor@mcmovil.cl", "Supervisor123"),
    Triple("Técnico", "tecnico@mcmovil.cl", "Tecnico123"),
    Triple("Cliente", "cliente@mcmovil.cl", "Cliente123")
)

@Composable
fun LoginScreen(
    cargando: Boolean,
    error: String?,
    onLogin: (String, String) -> Unit,
    onIrRegistro: () -> Unit,
    onIrRecuperar: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("MCmovil Care", style = MaterialTheme.typography.headlineMedium)
        Text("Inicia sesión para continuar", style = MaterialTheme.typography.bodyLarge)
        OutlinedTextField(email, { email = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(password, { password = it }, label = { Text("Contraseña") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        Button(onClick = { onLogin(email, password) }, enabled = !cargando, modifier = Modifier.fillMaxWidth()) {
            Text(if (cargando) "Ingresando..." else "Ingresar")
        }
        OutlinedButton(onClick = onIrRegistro, modifier = Modifier.fillMaxWidth()) { Text("Crear cuenta") }
        OutlinedButton(onClick = onIrRecuperar, modifier = Modifier.fillMaxWidth()) { Text("Recuperar contraseña") }
        if (cargando) CircularProgressIndicator()

        Text("Cuentas de prueba", style = MaterialTheme.typography.titleMedium)
        CUENTAS_PRUEBA.forEach { (rol, correo, clave) ->
            OutlinedButton(
                onClick = {
                    email = correo
                    password = clave
                    onLogin(correo, clave)
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("$rol: $correo")
            }
        }
    }
}
