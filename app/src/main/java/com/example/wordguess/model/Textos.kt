package com.example.wordguess.model


object Textos {
    fun faltanLetras(i: Idioma) = if (i == Idioma.ES) "Faltan letras" else "Not enough letters"
    fun noEstaEnLista(i: Idioma) = if (i == Idioma.ES) "No está en la lista de palabras" else "Not in word list"
    fun tituloGanaste(i: Idioma) = if (i == Idioma.ES) "¡Ganaste!" else "You won!"
    fun tituloPerdiste(i: Idioma) = if (i == Idioma.ES) "Se acabaron los intentos" else "Out of attempts"
    fun laPalabraEra(i: Idioma, palabra: String) =
        if (i == Idioma.ES) "La palabra era $palabra" else "The word was $palabra"

    fun significado(texto: String) = "Meaning: $texto"
    fun resueltaEn(i: Idioma, intentos: Int) =
        if (i == Idioma.ES) "La resolviste en $intentos intento(s)" else "Solved in $intentos attempt(s)"
    fun jugarOtra(i: Idioma) = if (i == Idioma.ES) "jugar otra" else "play again"
    fun verEstadisticas(i: Idioma) = if (i == Idioma.ES) "estadísticas" else "statistics"
}