package com.example.mcmovilcare.viewmodel

import com.example.mcmovilcare.model.Equipo
import com.example.mcmovilcare.repository.EquipoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
class GestionEquiposViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repo = mockk<EquipoRepository>(relaxed = true)

    @Before
    fun setup() { Dispatchers.setMain(dispatcher) }
    @After
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun cargaEquiposAlIniciar() = runTest(dispatcher) {
        every { repo.observarEquipos() } returns flowOf(listOf(Equipo(1, "Notebook", "Lenovo", "IdeaPad", "En diagnóstico")))

        val vm = GestionEquiposViewModel(repo)

        assertEquals(1, vm.uiState.value.equipos.size)
        assertEquals("Notebook", vm.uiState.value.equipos[0].nombre)
    }

    @Test
    fun guardarCreaYActualiza() = runTest(dispatcher) {
        every { repo.observarEquipos() } returns flowOf(emptyList())
        coEvery { repo.crear(any()) } returns Equipo(1, "Tablet", "Samsung", "A8", "Disponible")
        coEvery { repo.actualizar(any()) } returns Equipo(1, "Tablet", "Samsung", "A8", "En reparación")
        val vm = GestionEquiposViewModel(repo)

        vm.guardar(null, "Tablet", "Samsung", "A8", "Disponible")
        assertEquals("Equipo creado", vm.uiState.value.mensaje)
        coVerify { repo.crear(match { it.nombre == "Tablet" }) }

        vm.guardar(1, "Tablet", "Samsung", "A8", "En reparación")
        assertEquals("Equipo actualizado", vm.uiState.value.mensaje)
        coVerify { repo.actualizar(match { it.id == 1 }) }
    }

    @Test
    fun eliminarYLimpiaMensaje() = runTest(dispatcher) {
        every { repo.observarEquipos() } returns flowOf(emptyList())
        coEvery { repo.eliminar(1) } returns Unit
        val vm = GestionEquiposViewModel(repo)

        vm.eliminar(1)
        assertEquals("Equipo eliminado", vm.uiState.value.mensaje)
        coVerify { repo.eliminar(1) }

        vm.limpiarMensaje()
        assertEquals(null, vm.uiState.value.mensaje)
        assertEquals(null, vm.uiState.value.error)
    }

    @Test
    fun manejaErroresHttpYConexion() = runTest(dispatcher) {
        every { repo.observarEquipos() } returns flowOf(emptyList())
        val body = "".toResponseBody("text/plain".toMediaType())
        coEvery { repo.eliminar(any()) } throws HttpException(Response.error<Any>(403, body))
        val vm = GestionEquiposViewModel(repo)

        vm.eliminar(1)
        assertEquals("No tienes permisos para esta acción.", vm.uiState.value.error)

        coEvery { repo.eliminar(any()) } throws HttpException(Response.error<Any>(401, body))
        vm.eliminar(1)
        assertEquals("Sesión inválida. Vuelve a iniciar sesión.", vm.uiState.value.error)

        coEvery { repo.eliminar(any()) } throws IOException("down")
        vm.eliminar(1)
        assertEquals("No se pudo conectar con el servidor.", vm.uiState.value.error)
    }
}
