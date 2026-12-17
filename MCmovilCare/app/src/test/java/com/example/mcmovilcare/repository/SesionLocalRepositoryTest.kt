package com.example.mcmovilcare.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.mcmovilcare.model.SesionUsuario
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SesionLocalRepositoryTest {

    private fun prefsMock(stored: MutableMap<String, Any?> = mutableMapOf()): Pair<Context, SharedPreferences> {
        val context = mockk<Context>()
        val prefs = mockk<SharedPreferences>()
        val editor = mockk<SharedPreferences.Editor>(relaxed = true)
        every { context.getSharedPreferences("mcmovil_sesion", Context.MODE_PRIVATE) } returns prefs
        every { prefs.edit() } returns editor
        every { editor.putString(any(), any()) } answers { stored[firstArg()] = secondArg<String?>(); editor }
        every { editor.putLong(any(), any()) } answers { stored[firstArg()] = secondArg<Long>(); editor }
        every { editor.clear() } answers { stored.clear(); editor }
        every { prefs.getString(any(), any()) } answers { (stored[firstArg()] as String?) ?: secondArg() }
        every { prefs.getLong(any(), any()) } answers { (stored[firstArg()] as? Long) ?: secondArg() }
        return context to prefs
    }

    @Test
    fun guardaYObtieneSesion() {
        val (context, _) = prefsMock()
        val repo = SesionLocalRepository(context)

        repo.guardar(SesionUsuario("token-1", 7, "Ana", "ana@mcmovil.cl", "ADMIN"))
        val actual = repo.obtener()

        assertEquals("token-1", actual?.token)
        assertEquals(7L, actual?.id)
        assertEquals("Ana", actual?.nombre)
        assertEquals("ana@mcmovil.cl", actual?.email)
        assertEquals("ADMIN", actual?.rol)
        assertEquals("token-1", repo.token())
    }

    @Test
    fun limpiarEliminaSesion() {
        val (context, prefs) = prefsMock(mutableMapOf("token" to "t", "id" to 1L, "nombre" to "A", "email" to "a@a.cl", "rol" to "CLIENTE"))
        val repo = SesionLocalRepository(context)

        repo.limpiar()

        verify { prefs.edit() }
        assertNull(repo.obtener())
    }

    @Test
    fun obtenerSinTokenRetornaNull() {
        val (context, _) = prefsMock(mutableMapOf("nombre" to "x"))
        val repo = SesionLocalRepository(context)

        assertNull(repo.obtener())
    }
}
