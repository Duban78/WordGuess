package com.example.wordguess.model

import com.example.wordguess.Estado

const val LONGITUD_PALABRA = 5

// Todo lo que la pantalla de juego necesita para dibujarse.
// Las funciones devuelven un estado NUEVO (no modifican el actual).
data class EstadoJuego(
    val secreta: String = "",
    val maxIntentos: Int = 6,
    val idioma: Idioma = Idioma.ES,
    val intentos: List<List<LetraEvaluada>> = emptyList(),   // intentos ya enviados
    val actual: String = "",                                   // lo que se está escribiendo
    val terminada: Boolean = false,
    val gano: Boolean = false,
    val puntos: Int = 0,                                       // puntaje de la partida
    val mensaje: String? = null,                               // aviso temporal para el jugador
    val estadoTeclas: Map<Char, Estado> = emptyMap()           // color de cada tecla
) {

    // Letra y color de una celda del tablero (fila y columna empiezan en 0)
    fun celda(fila: Int, columna: Int): LetraEvaluada = when {
        fila < intentos.size -> intentos[fila][columna]
        fila == intentos.size && columna < actual.length ->
            LetraEvaluada(actual[columna], Estado.VACIA)
        else -> LetraEvaluada(' ', Estado.VACIA)
    }

    fun escribir(letra: Char): EstadoJuego =
        if (terminada || actual.length >= LONGITUD_PALABRA) this
        else copy(actual = actual + letra, mensaje = null)

    fun borrar(): EstadoJuego =
        if (terminada || actual.isEmpty()) this
        else copy(actual = actual.dropLast(1), mensaje = null)

    fun enviar(): EstadoJuego {
        if (terminada) return this
        if (actual.length < LONGITUD_PALABRA) {
            return copy(mensaje = Textos.faltanLetras(idioma))
        }
        if (!Diccionario.esValida(actual, idioma)) {
            return copy(mensaje = Textos.noEstaEnLista(idioma))
        }

        val evaluado = Evaluador.evaluar(actual, secreta)
        val nuevosIntentos = intentos + listOf(evaluado)
        val acerto = actual == secreta
        val puntosGanados = calcularPuntos(evaluado)

        return copy(
            intentos = nuevosIntentos,
            actual = "",
            terminada = acerto || nuevosIntentos.size >= maxIntentos,
            gano = acerto,
            puntos = puntos + puntosGanados,
            mensaje = null,
            estadoTeclas = actualizarTeclas(evaluado)
        )
    }

    // Puntos de un intento: verde +200, amarilla +100, gris -10
    private fun calcularPuntos(evaluado: List<LetraEvaluada>): Int {
        var total = 0
        for (letra in evaluado) {
            total += when (letra.estado) {
                Estado.CORRECTA -> 200
                Estado.PRESENTE -> 100
                Estado.AUSENTE -> -10
                Estado.VACIA -> 0
            }
        }
        return total
    }

    // Cada tecla guarda su mejor color: verde > amarillo > gris
    private fun actualizarTeclas(evaluado: List<LetraEvaluada>): Map<Char, Estado> {
        val mapa = estadoTeclas.toMutableMap()
        for (letra in evaluado) {
            val previo = mapa[letra.letra]
            if (previo == null || prioridad(letra.estado) > prioridad(previo)) {
                mapa[letra.letra] = letra.estado
            }
        }
        return mapa
    }

    private fun prioridad(estado: Estado): Int = when (estado) {
        Estado.CORRECTA -> 3
        Estado.PRESENTE -> 2
        Estado.AUSENTE -> 1
        Estado.VACIA -> 0
    }
}