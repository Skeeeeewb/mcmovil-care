package com.example.mcmovilcare.repository

import android.content.Context
import com.example.mcmovilcare.model.SesionUsuario

class SesionLocalRepository(context: Context) {
    private val prefs = context.getSharedPreferences("mcmovil_sesion", Context.MODE_PRIVATE)

    fun guardar(sesion: SesionUsuario) {
        prefs.edit()
            .putString("token", sesion.token)
            .putLong("id", sesion.id)
            .putString("nombre", sesion.nombre)
            .putString("email", sesion.email)
            .putString("rol", sesion.rol)
            .apply()
    }

    fun obtener(): SesionUsuario? {
        val token = prefs.getString("token", null) ?: return null
        return SesionUsuario(
            token = token,
            id = prefs.getLong("id", 0),
            nombre = prefs.getString("nombre", "") ?: "",
            email = prefs.getString("email", "") ?: "",
            rol = prefs.getString("rol", "") ?: ""
        )
    }

    fun token(): String? = prefs.getString("token", null)

    fun limpiar() {
        prefs.edit().clear().apply()
    }
}
