package com.example.wordguess

import com.example.wordguess.model.Estadisticas
import com.example.wordguess.model.Evaluador
import com.example.wordguess.model.conPartida
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {


    @Test
    fun evaluador_letrasRepetidas_noPintaMasAmarillosDeLosQueHay() {
        // secreta PERRO tiene 2 R; el intento ERROR tiene 3 R
        val resultado = Evaluador.evaluar("ERROR", "PERRO")

        val esperado = listOf(
            Estado.PRESENTE,  // E
            Estado.PRESENTE,  // R (queda una R sin usar en la secreta)
            Estado.CORRECTA,  // R (posición exacta)
            Estado.PRESENTE,  // O
            Estado.AUSENTE    // R (ya no quedan R disponibles)
        )
        assertEquals(esperado, resultado.map { it.estado })
    }


    @Test
    fun estadisticas_perderReiniciaRachaPeroConservaLaMejor() {
        val inicial = Estadisticas(
            partidasJugadas = 0,
            victorias = 0,
            rachaActual = 0,
            mejorRacha = 0,
            distribucion = List(6) { 0 }
        )

        val stats = inicial
            .conPartida(gano = true, intentos = 2, puntos = 900)
            .conPartida(gano = true, intentos = 4, puntos = 700)
            .conPartida(gano = false, intentos = 6, puntos = 100)

        assertEquals(0, stats.rachaActual)
        assertEquals(2, stats.mejorRacha)
        assertEquals(900, stats.mejorPuntaje)
        assertEquals(66, stats.porcentajeVictorias)  // 2 de 3
    }
}