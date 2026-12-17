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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun RecuperarPasswordScreen(
    cargando: Boolean,
    error: String?,
    mensaje: String?,
    codigoDemo: String?,
    onSolicitarCodigo: (String) -> Unit,
    onRestablecer: (String, String, String) -> Unit,
    onVolver: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var nuevaPassword by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Recuperar contraseña", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(email, { email = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { onSolicitarCodigo(email) }, enabled = !cargando, modifier = Modifier.fillMaxWidth()) { Text("Generar código") }
        if (codigoDemo != null) Text("Código demo (académico): $codigoDemo", color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(codigo, { codigo = it }, label = { Text("Código") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(nuevaPassword, { nuevaPassword = it }, label = { Text("Nueva contraseña") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
        if (mensaje != null) Text(mensaje, color = MaterialTheme.colorScheme.primary)
        Button(onClick = { onRestablecer(email, codigo, nuevaPassword) }, enabled = !cargando, modifier = Modifier.fillMaxWidth()) { Text("Restablecer contraseña") }
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}
