package com.example.mcmovilcare.repository

import com.example.mcmovilcare.model.AuthResponse
import com.example.mcmovilcare.model.LoginRequest
import com.example.mcmovilcare.model.PerfilUpdateRequest
import com.example.mcmovilcare.model.RecuperarPasswordRequest
import com.example.mcmovilcare.model.RegistroRequest
import com.example.mcmovilcare.model.RestablecerPasswordRequest
import com.example.mcmovilcare.model.SesionUsuario
import com.example.mcmovilcare.model.UsuarioDto

class AuthRepository(
    private val api: AuthApi = ApiClient.authApi,
    private val sesionLocal: SesionLocalRepository
) {
    init {
        ApiClient.tokenProveedor = { sesionLocal.token() }
    }

    fun sesionActual(): SesionUsuario? = sesionLocal.obtener()

    suspend fun login(email: String, password: String): SesionUsuario =
        guardar(api.login(LoginRequest(email.trim(), password)))

    suspend fun registrar(nombre: String, email: String, password: String): SesionUsuario =
        guardar(api.register(RegistroRequest(nombre.trim(), email.trim(), password)))

    suspend fun recuperar(email: String) = api.recuperar(RecuperarPasswordRequest(email.trim()))

    suspend fun restablecer(email: String, codigo: String, nuevaPassword: String) =
        api.restablecer(RestablecerPasswordRequest(email.trim(), codigo.trim(), nuevaPassword))

    suspend fun perfil(): UsuarioDto = api.perfil()

    suspend fun actualizarPerfil(nombre: String, email: String): UsuarioDto {
        val actualizado = api.actualizarPerfil(PerfilUpdateRequest(nombre.trim(), email.trim()))
        val actual = sesionLocal.obtener()
        if (actual != null) {
            sesionLocal.guardar(actual.copy(nombre = actualizado.nombre, email = actualizado.email, rol = actualizado.rol))
        }
        return actualizado
    }

    suspend fun listarUsuarios() = api.listarUsuarios()

    suspend fun cambiarRol(id: Long, rol: String) = api.cambiarRol(id, com.example.mcmovilcare.model.CambioRolRequest(rol))

    suspend fun logout() {
        runCatching { api.logout() }
        sesionLocal.limpiar()
    }

    fun limpiarSesionLocal() = sesionLocal.limpiar()

    private fun guardar(response: AuthResponse): SesionUsuario {
        val sesion = SesionUsuario(
            token = response.token,
            id = response.usuario.id,
            nombre = response.usuario.nombre,
            email = response.usuario.email,
            rol = response.usuario.rol
        )
        sesionLocal.guardar(sesion)
        return sesion
    }
}
