package com.example.wordguess.data

import android.content.Context
import com.example.wordguess.model.Estadisticas
import com.example.wordguess.model.conPartida

// Guarda y lee las estadísticas en el celular (SharedPreferences)
class RepositorioEstadisticas(context: Context) {

    private val prefs = context.getSharedPreferences("estadisticas", Context.MODE_PRIVATE)

    fun leer(): Estadisticas {
        val guardada = (prefs.getString("distribucion", null) ?: "0,0,0,0,0,0")
            .split(",")
            .map { it.toIntOrNull() ?: 0 }

        return Estadisticas(
            partidasJugadas = prefs.getInt("partidas", 0),
            victorias = prefs.getInt("victorias", 0),
            rachaActual = prefs.getInt("racha_actual", 0),
            mejorRacha = prefs.getInt("mejor_racha", 0),
            distribucion = List(6) { guardada.getOrElse(it) { 0 } },
            mejorPuntaje = prefs.getInt("mejor_puntaje", 0)
        )
    }

    fun registrarPartida(gano: Boolean, intentos: Int, puntos: Int) {
        guardar(leer().conPartida(gano, intentos, puntos))
    }

    fun borrar() {
        prefs.edit().clear().apply()
    }

    private fun guardar(e: Estadisticas) {
        prefs.edit()
            .putInt("partidas", e.partidasJugadas)
            .putInt("victorias", e.victorias)
            .putInt("racha_actual", e.rachaActual)
            .putInt("mejor_racha", e.mejorRacha)
            .putInt("mejor_puntaje", e.mejorPuntaje)
            .putString("distribucion", e.distribucion.joinToString(","))
            .apply()
    }
}