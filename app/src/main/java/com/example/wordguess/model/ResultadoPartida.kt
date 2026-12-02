package com.example.wordguess.model

// Devuelve las estadísticas actualizadas después de terminar una partida.
fun Estadisticas.conPartida(gano: Boolean, intentos: Int, puntos: Int): Estadisticas {
    val nuevaRacha = if (gano) rachaActual + 1 else 0

    val nuevaDistribucion = distribucion.toMutableList()
    if (gano && intentos in 1..nuevaDistribucion.size) {
        nuevaDistribucion[intentos - 1] = nuevaDistribucion[intentos - 1] + 1
    }

    return copy(
        partidasJugadas = partidasJugadas + 1,
        victorias = victorias + (if (gano) 1 else 0),
        rachaActual = nuevaRacha,
        mejorRacha = maxOf(mejorRacha, nuevaRacha),
        mejorPuntaje = maxOf(mejorPuntaje, puntos),
        distribucion = nuevaDistribucion
    )
}