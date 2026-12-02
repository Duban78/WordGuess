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
            Logro("Calentando", "Gana 2 partidas seguidas", mejorRacha >= 2),
            Logro("En racha", "Gana 3 partidas seguidas", mejorRacha >= 3),
            Logro("Buen puntaje", "Consigue 1500 puntos en una partida", mejorPuntaje >= 1500),
            Logro("Maestro de puntos", "Consigue 2500 puntos en una partida", mejorPuntaje >= 2500)
        )
}