package com.example.wordguess.data

import android.content.Context
import com.example.wordguess.model.Ajustes
import com.example.wordguess.model.Dificultad
import com.example.wordguess.model.Idioma

// Guarda y lee la dificultad y el idioma elegidos (SharedPreferences)
class RepositorioAjustes(context: Context) {

    private val prefs = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    fun leer(): Ajustes {
        val dificultad = Dificultad.values()
            .getOrElse(prefs.getInt("dificultad", 0)) { Dificultad.FACIL }
        val idioma = Idioma.values()
            .getOrElse(prefs.getInt("idioma", 0)) { Idioma.ES }
        return Ajustes(dificultad, idioma)
    }

    fun guardar(ajustes: Ajustes) {
        prefs.edit()
            .putInt("dificultad", ajustes.dificultad.ordinal)
            .putInt("idioma", ajustes.idioma.ordinal)
            .apply()
    }
}