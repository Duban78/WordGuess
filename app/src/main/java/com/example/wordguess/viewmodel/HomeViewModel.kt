package com.example.wordguess.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.wordguess.data.RepositorioAjustes
import com.example.wordguess.model.Ajustes
import com.example.wordguess.model.Dificultad
import com.example.wordguess.model.Idioma
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = RepositorioAjustes(application)

    val nombreJuego = "word guess master"
    val descripcion = "guess the 5-letter word"

    private val _ajustes = MutableStateFlow(repositorio.leer())
    val ajustes: StateFlow<Ajustes> = _ajustes.asStateFlow()

    fun cambiarDificultad(dificultad: Dificultad) {
        actualizar(_ajustes.value.copy(dificultad = dificultad))
    }

    fun cambiarIdioma(idioma: Idioma) {
        actualizar(_ajustes.value.copy(idioma = idioma))
    }

    private fun actualizar(nuevos: Ajustes) {
        repositorio.guardar(nuevos)
        _ajustes.value = nuevos
    }
}