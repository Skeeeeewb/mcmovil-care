package com.example.mcmovilcare.repository

import com.example.mcmovilcare.model.AuthResponse
import com.example.mcmovilcare.model.CambioRolRequest
import com.example.mcmovilcare.model.MensajeApiResponse
import com.example.mcmovilcare.model.SesionUsuario
import com.example.mcmovilcare.model.UsuarioDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthRepositoryTest {

    private val api = mockk<AuthApi>()
    private val sesionLocal = mockk<SesionLocalRepository>(relaxed = true)

    private fun repo(): AuthRepository = AuthRepository(api, sesionLocal)

    @Test
    fun loginGuardaSesionYToken() = runTest {
        every { sesionLocal.token() } returns null
        coEvery { api.login(any()) } returns AuthResponse("tok-1", UsuarioDto(1, "Ana", "ana@mcmovil.cl", "CLIENTE"))

        val sesion = repo().login("ana@mcmovil.cl", "Clave123")

        assertEquals("tok-1", sesion.token)
        assertEquals("CLIENTE", sesion.rol)
        verify { sesionLocal.guardar(match { it.token == "tok-1" && it.email == "ana@mcmovil.cl" }) }
    }

    @Test
    fun registrarGuardaSesion() = runTest {
        every { sesionLocal.token() } returns null
        coEvery { api.register(any()) } returns AuthResponse("tok-2", UsuarioDto(2, "Beto", "beto@mcmovil.cl", "CLIENTE"))

        val sesion = repo().registrar("Beto", "beto@mcmovil.cl", "Clave123")

        assertEquals(2L, sesion.id)
        coVerify { api.register(match { it.nombre == "Beto" && it.email == "beto@mcmovil.cl" }) }
    }

    @Test
    fun recuperarYRestablecerDeleganApi() = runTest {
        every { sesionLocal.token() } returns null
        coEvery { api.recuperar(any()) } returns MensajeApiResponse("ok", "123456")
        coEvery { api.restablecer(any()) } returns MensajeApiResponse("actualizada")

        val repo = repo()
        val rec = repo.recuperar("ana@mcmovil.cl")
        val res = repo.restablecer("ana@mcmovil.cl", "123456", "Nueva123")

        assertEquals("123456", rec.codigoDemo)
        assertEquals("actualizada", res.mensaje)
    }

    @Test
    fun actualizarPerfilActualizaSesionLocalCuandoExiste() = runTest {
        every { sesionLocal.token() } returns "tok"
        every { sesionLocal.obtener() } returns SesionUsuario("tok", 1, "Ana", "ana@mcmovil.cl", "CLIENTE")
        coEvery { api.actualizarPerfil(any()) } returns UsuarioDto(1, "Ana 2", "ana2@mcmovil.cl", "CLIENTE")

        val actualizado = repo().actualizarPerfil("Ana 2", "ana2@mcmovil.cl")

        assertEquals("Ana 2", actualizado.nombre)
        verify { sesionLocal.guardar(match { it.nombre == "Ana 2" && it.email == "ana2@mcmovil.cl" }) }
    }

    @Test
    fun logoutLimpiaSesionAunqueFalleApi() = runTest {
        every { sesionLocal.token() } returns "tok"
        coEvery { api.logout() } throws RuntimeException("sin red")

        repo().logout()

        verify { sesionLocal.limpiar() }
    }

    @Test
    fun listarYCambiarRolDeleganApi() = runTest {
        every { sesionLocal.token() } returns "tok"
        coEvery { api.listarUsuarios() } returns listOf(UsuarioDto(1, "Ana", "ana@mcmovil.cl", "CLIENTE"))
        coEvery { api.cambiarRol(1, any()) } returns UsuarioDto(1, "Ana", "ana@mcmovil.cl", "TECNICO")

        val repo = repo()
        val usuarios = repo.listarUsuarios()
        val cambiado = repo.cambiarRol(1, "TECNICO")

        assertEquals(1, usuarios.size)
        assertEquals("TECNICO", cambiado.rol)
        coVerify { api.cambiarRol(1, CambioRolRequest("TECNICO")) }
    }

    @Test
    fun sesionActualYLimpiezaDeleganLocal() {
        every { sesionLocal.token() } returns null
        every { sesionLocal.obtener() } returns SesionUsuario("t", 1, "A", "a@a.cl", "CLIENTE")

        val repo = repo()
        assertEquals("CLIENTE", repo.sesionActual()?.rol)
        repo.limpiarSesionLocal()
        verify { sesionLocal.limpiar() }
    }
}
