package com.example.wordguess.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.wordguess.data.RepositorioAjustes
import com.example.wordguess.data.RepositorioEstadisticas
import com.example.wordguess.model.Diccionario
import com.example.wordguess.model.EstadoJuego
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class JuegoViewModel(application: Application) : AndroidViewModel(application) {

    private val repoEstadisticas = RepositorioEstadisticas(application)
    private val repoAjustes = RepositorioAjustes(application)

    private val _estado = MutableStateFlow(crearPartida())
    val estado: StateFlow<EstadoJuego> = _estado.asStateFlow()

    // Empieza una partida con la dificultad y el idioma guardados
    private fun crearPartida(): EstadoJuego {
        val ajustes = repoAjustes.leer()
        return EstadoJuego(
            secreta = Diccionario.palabraAleatoria(ajustes.idioma),
            maxIntentos = ajustes.dificultad.intentos,
            idioma = ajustes.idioma
        )
    }

    fun nuevaPartida() {
        _estado.value = crearPartida()
    }

    fun escribirLetra(letra: Char) {
        _estado.value = _estado.value.escribir(letra)
    }

    fun borrar() {
        _estado.value = _estado.value.borrar()
    }

    fun enviar() {
        val antes = _estado.value
        val despues = antes.enviar()
        _estado.value = despues

        // Si esta jugada terminó la partida, se guardan las estadísticas (una sola vez)
        if (despues.terminada && !antes.terminada) {
            repoEstadisticas.registrarPartida(despues.gano, despues.intentos.size, despues.puntos)
        }
    }
}