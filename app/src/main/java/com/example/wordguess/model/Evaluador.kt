package com.example.wordguess.model

import com.example.wordguess.Estado

// Compara un intento con la palabra secreta y devuelve el color de cada letra.
object Evaluador {

    fun evaluar(intento: String, secreta: String): List<LetraEvaluada> {
        val resultado = MutableList(intento.length) {
            LetraEvaluada(intento[it], Estado.AUSENTE)
        }

        // 1) Letras de la secreta que NO quedaron en verde (se pueden usar para amarillos)
        val disponibles = HashMap<Char, Int>()
        for (i in secreta.indices) {
            if (intento[i] != secreta[i]) {
                disponibles[secreta[i]] = (disponibles[secreta[i]] ?: 0) + 1
            }
        }

        // 2) Verdes: letra correcta en la posición correcta
        for (i in intento.indices) {
            if (intento[i] == secreta[i]) {
                resultado[i] = LetraEvaluada(intento[i], Estado.CORRECTA)
            }
        }

        // 3) Amarillos: la letra está en la palabra, pero en otra posición
        //    (se gasta una "copia" de la letra por cada amarillo, para manejar letras repetidas)
        for (i in intento.indices) {
            if (resultado[i].estado == Estado.CORRECTA) continue
            val cantidad = disponibles[intento[i]] ?: 0
            if (cantidad > 0) {
                resultado[i] = LetraEvaluada(intento[i], Estado.PRESENTE)
                disponibles[intento[i]] = cantidad - 1
            }
        }
        return resultado
    }
}