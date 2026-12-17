package com.example.mcmovilcare.viewmodel

import android.app.Application
import com.example.mcmovilcare.model.UsuarioDto
import com.example.mcmovilcare.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.unmockkConstructor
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
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AdminUsuariosViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val app = mockk<Application>(relaxed = true)
    private val repo = mockk<AuthRepository>(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        mockkConstructor(AuthRepository::class)
    }

    @After
    fun tearDown() {
        unmockkConstructor(AuthRepository::class)
        Dispatchers.resetMain()
    }

    private fun stubRepo() {
        coEvery { anyConstructed<AuthRepository>().listarUsuarios() } coAnswers { repo.listarUsuarios() }
        coEvery { anyConstructed<AuthRepository>().cambiarRol(any(), any()) } coAnswers { repo.cambiarRol(firstArg(), secondArg()) }
    }

    @Test
    fun cargaUsuariosAlIniciar() = runTest(dispatcher) {
        coEvery { repo.listarUsuarios() } returns listOf(UsuarioDto(1, "Ana", "ana@mcmovil.cl", "ADMIN"))
        stubRepo()

        val vm = AdminUsuariosViewModel(app)

        assertEquals(1, vm.uiState.value.usuarios.size)
        assertEquals("ADMIN", vm.uiState.value.usuarios[0].rol)
    }

    @Test
    fun cambiarRolActualizaYRecarga() = runTest(dispatcher) {
        coEvery { repo.listarUsuarios() } returns listOf(UsuarioDto(1, "Ana", "ana@mcmovil.cl", "CLIENTE"))
        coEvery { repo.cambiarRol(1, "TECNICO") } returns UsuarioDto(1, "Ana", "ana@mcmovil.cl", "TECNICO")
        stubRepo()

        val vm = AdminUsuariosViewModel(app)
        vm.cambiarRol(1, "TECNICO")

        assertEquals("Rol actualizado", vm.uiState.value.mensaje)
    }

    @Test
    fun manejaErroresHttpYConexion() = runTest(dispatcher) {
        val body = "".toResponseBody("text/plain".toMediaType())
        coEvery { repo.listarUsuarios() } throws HttpException(Response.error<Any>(403, body))
        stubRepo()
        val vm = AdminUsuariosViewModel(app)
        assertEquals("Solo ADMIN puede gestionar usuarios.", vm.uiState.value.error)

        coEvery { repo.listarUsuarios() } throws IOException("down")
        vm.cargar()
        assertEquals("No se pudo conectar con el servidor.", vm.uiState.value.error)
    }
}
