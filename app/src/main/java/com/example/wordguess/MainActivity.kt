package com.example.wordguess

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.wordguess.view.EstadisticasScreen
import com.example.wordguess.view.HomeScreen
import com.example.wordguess.view.JuegoScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppWordGuess()
        }
    }
}

@Composable
fun AppWordGuess() {
    // Pantalla actual (se conserva al rotar el celular)
    val pantallaActual = rememberSaveable { mutableStateOf(Pantalla.HOME) }

    // El botón "atrás" del celular vuelve al inicio
    BackHandler(enabled = pantallaActual.value != Pantalla.HOME) {
        pantallaActual.value = Pantalla.HOME
    }

    when (pantallaActual.value) {
        Pantalla.HOME -> HomeScreen(pantallaActual)
        Pantalla.JUEGO -> JuegoScreen(pantallaActual)
        Pantalla.ESTADISTICAS -> EstadisticasScreen(pantallaActual)
    }
}

enum class Pantalla {
    HOME,
    JUEGO,
    ESTADISTICAS
}

enum class Estado {
    CORRECTA,   // verde
    PRESENTE,   // amarillo
    AUSENTE,    // gris
    VACIA       // todavía sin letra
}