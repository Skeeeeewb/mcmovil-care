package com.example.mcmovilcare.viewmodel

import com.example.mcmovilcare.model.Atencion
import com.example.mcmovilcare.repository.AtencionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AtencionesViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun `expone atenciones del repositorio`() = runTest(dispatcher) {
        val repository = mockk<AtencionRepository>()
        coEvery { repository.listar() } returns listOf(
            Atencion(1001, 1, "En diagnóstico", "Diagnóstico", 45000)
        )

        val viewModel = AtencionesViewModel(repository)

        assertEquals(1001, viewModel.uiState.value.atenciones[0].id)
        coVerify { repository.listar() }
    }

    @Test
    fun `guardar crea atencion y recarga listado`() = runTest(dispatcher) {
        val repository = mockk<AtencionRepository>(relaxed = true)
        coEvery { repository.listar() } returns listOf(
            Atencion(1, 2, "En diagnóstico", "Pantalla rota", 50000)
        )

        val viewModel = AtencionesViewModel(repository)
        viewModel.guardar(null, "2", "Pantalla rota", "50000", "En diagnóstico")

        coVerify { repository.crear(match { it.equipoId == 2 && it.cotizacion == 50000 }) }
        assertEquals("Atención guardada", viewModel.uiState.value.mensaje)
    }
}
