package com.example.wordguess.model

data class Estadisticas(
    val partidasJugadas: Int,
    val victorias: Int,
    val rachaActual: Int,
    val mejorRacha: Int,
    // victorias según el intento: posición 0 = intento 1, ..., posición 5 = intento 6
    val distribucion: List<Int>,
    val mejorPuntaje: Int = 0   // más puntos conseguidos en una sola partida
) {
    val porcentajeVictorias: Int
        get() = if (partidasJugadas == 0) 0 else victorias * 100 / partidasJugadas

    // Logros: se calculan con los datos guardados
    val logros: List<Logro>
        get() = listOf(
            Logro("Warming up", "Win 2 games in a row", mejorRacha >= 2),
            Logro("On a roll", "Win 3 games in a row", mejorRacha >= 3),
            Logro("Nice score", "Score 1500 points in one game", mejorPuntaje >= 1500),
            Logro("Score master", "Score 2500 points in one game", mejorPuntaje >= 2500)
        )
}