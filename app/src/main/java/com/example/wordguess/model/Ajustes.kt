package com.example.wordguess.model

enum class Idioma { ES, EN }

// Dificultad = cantidad de intentos que tiene el jugador
enum class Dificultad(val intentos: Int) {
    FACIL(6),
    MEDIO(5),
    DIFICIL(4)
}

data class Ajustes(
    val dificultad: Dificultad = Dificultad.FACIL,
    val idioma: Idioma = Idioma.ES
)