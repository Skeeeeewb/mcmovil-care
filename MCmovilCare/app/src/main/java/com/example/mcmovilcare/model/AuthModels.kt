package com.example.mcmovilcare.model

data class LoginRequest(val email: String, val password: String)
data class RegistroRequest(val nombre: String, val email: String, val password: String)
data class RecuperarPasswordRequest(val email: String)
data class RestablecerPasswordRequest(val email: String, val codigo: String, val nuevaPassword: String)
data class PerfilUpdateRequest(val nombre: String, val email: String)
data class CambioRolRequest(val rol: String)

data class UsuarioDto(val id: Long = 0, val nombre: String = "", val email: String = "", val rol: String = "")
data class AuthResponse(val token: String = "", val usuario: UsuarioDto = UsuarioDto())
data class MensajeApiResponse(val mensaje: String = "", val codigoDemo: String? = null)

data class SesionUsuario(
    val token: String,
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String
)
