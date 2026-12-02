package com.example.wordguess.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.wordguess.data.RepositorioEstadisticas
import com.example.wordguess.model.Estadisticas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class EstadisticasViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = RepositorioEstadisticas(application)

    private val _estadisticas = MutableStateFlow(repositorio.leer())
    val estadisticas: StateFlow<Estadisticas> = _estadisticas.asStateFlow()

    // Se llama al abrir la pantalla para mostrar los datos más recientes
    fun recargar() {
        _estadisticas.value = repositorio.leer()
    }

    fun reiniciar() {
        repositorio.borrar()
        recargar()
    }
}