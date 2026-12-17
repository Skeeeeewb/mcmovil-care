package com.example.mcmovilcare.viewmodel

import android.app.Application
import com.example.mcmovilcare.model.MensajeApiResponse
import com.example.mcmovilcare.model.SesionUsuario
import com.example.mcmovilcare.model.UsuarioDto
import com.example.mcmovilcare.repository.AuthRepository
import com.example.mcmovilcare.repository.SesionManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val app = mockk<Application>(relaxed = true)
    private val repo = mockk<AuthRepository>(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        SesionManager.consumirEvento()
        every { repo.sesionActual() } returns null
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun vm() = SesionViewModel(app, repo)

    @Test
    fun loginExitosoActualizaSesion() = runTest(dispatcher) {
        val sesion = SesionUsuario("t1", 1, "Ana", "ana@mcmovil.cl", "CLIENTE")
        coEvery { repo.login("ana@mcmovil.cl", "Clave123") } returns sesion

        val vm = vm()
        vm.login("ana@mcmovil.cl", "Clave123")

        assertEquals("Ana", vm.uiState.value.sesion?.nombre)
        assertEquals("Sesión iniciada", vm.uiState.value.mensaje)
    }

    @Test
    fun registrarExitosoActualizaSesion() = runTest(dispatcher) {
        val sesion = SesionUsuario("t2", 2, "Beto", "beto@mcmovil.cl", "CLIENTE")
        coEvery { repo.registrar("Beto", "beto@mcmovil.cl", "Clave123") } returns sesion

        val vm = vm()
        vm.registrar("Beto", "beto@mcmovil.cl", "Clave123")

        assertEquals(2L, vm.uiState.value.sesion?.id)
        assertEquals("Cuenta creada", vm.uiState.value.mensaje)
    }

    @Test
    fun recuperarGuardaCodigoDemo() = runTest(dispatcher) {
        coEvery { repo.recuperar("ana@mcmovil.cl") } returns MensajeApiResponse("Código generado", "123456")

        val vm = vm()
        vm.recuperar("ana@mcmovil.cl")

        assertEquals("123456", vm.uiState.value.codigoDemo)
        assertEquals("Código generado", vm.uiState.value.mensaje)
    }

    @Test
    fun restablecerLimpiaCodigoDemo() = runTest(dispatcher) {
        coEvery { repo.restablecer("ana@mcmovil.cl", "123456", "Nueva123") } returns MensajeApiResponse("Contraseña actualizada")

        val vm = vm()
        vm.restablecer("ana@mcmovil.cl", "123456", "Nueva123")

        assertNull(vm.uiState.value.codigoDemo)
        assertEquals("Contraseña actualizada", vm.uiState.value.mensaje)
    }

    @Test
    fun actualizarPerfilRefrescaSesion() = runTest(dispatcher) {
        val sesion = SesionUsuario("t1", 1, "Ana 2", "ana2@mcmovil.cl", "CLIENTE")
        coEvery { repo.actualizarPerfil("Ana 2", "ana2@mcmovil.cl") } returns UsuarioDto(1, "Ana 2", "ana2@mcmovil.cl", "CLIENTE")
        every { repo.sesionActual() } returns sesion

        val vm = vm()
        vm.actualizarPerfil("Ana 2", "ana2@mcmovil.cl")

        assertEquals("Ana 2", vm.uiState.value.sesion?.nombre)
        assertEquals("Perfil actualizado", vm.uiState.value.mensaje)
    }

    @Test
    fun logoutLimpiaSesion() = runTest(dispatcher) {
        coEvery { repo.logout() } returns Unit

        val vm = vm()
        vm.logout()

        assertNull(vm.uiState.value.sesion)
        assertEquals("Sesión cerrada", vm.uiState.value.mensaje)
        coVerify { repo.logout() }
    }

    @Test
    fun sesionExpiradaLimpiaYNotifica() = runTest(dispatcher) {
        SesionManager.notificarSesionExpirada()
        val vm = vm()

        vm.sesionExpirada()

        assertNull(vm.uiState.value.sesion)
        assertEquals("La sesión expiró. Inicia sesión nuevamente.", vm.uiState.value.error)
        coVerify { repo.limpiarSesionLocal() }
        assertEquals(false, SesionManager.sesionExpirada.value)
    }

    @Test
    fun loginManejaErroresHttpYRed() = runTest(dispatcher) {
        val body = "".toResponseBody("text/plain".toMediaType())
        coEvery { repo.login(any(), any()) } throws HttpException(Response.error<Any>(401, body))
        val vm = vm()
        vm.login("a@mcmovil.cl", "x")
        assertEquals("Credenciales o sesión inválidas.", vm.uiState.value.error)

        coEvery { repo.login(any(), any()) } throws HttpException(Response.error<Any>(403, body))
        vm.login("a@mcmovil.cl", "x")
        assertEquals("No tienes permisos para esta acción.", vm.uiState.value.error)

        coEvery { repo.login(any(), any()) } throws IOException("down")
        vm.login("a@mcmovil.cl", "x")
        assertEquals("No se pudo conectar con el servidor.", vm.uiState.value.error)
    }

    @Test
    fun limpiarMensajesBorraEstado() = runTest(dispatcher) {
        coEvery { repo.recuperar(any()) } returns MensajeApiResponse("Código generado", "123456")
        val vm = vm()
        vm.recuperar("a@mcmovil.cl")
        vm.limpiarMensajes()

        assertNull(vm.uiState.value.mensaje)
        assertNull(vm.uiState.value.error)
        assertNull(vm.uiState.value.codigoDemo)
    }
}
