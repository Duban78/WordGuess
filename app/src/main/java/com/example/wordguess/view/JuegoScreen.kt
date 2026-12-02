package com.example.wordguess.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordguess.Estado
import com.example.wordguess.Pantalla
import com.example.wordguess.model.LONGITUD_PALABRA
import com.example.wordguess.model.Significados
import com.example.wordguess.model.Textos
import com.example.wordguess.viewmodel.JuegoViewModel

private val filasTeclado = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

@Composable
fun JuegoScreen(pantalla: MutableState<Pantalla>) {
    val viewModel: JuegoViewModel = viewModel()
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()   // evita que quede debajo de las barras del sistema
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Barra superior: intento actual, puntaje y botón X para volver al inicio
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.size(48.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Si la partida terminó muestra los intentos usados; si no, el intento en el que va
                Text(
                    text = "attempt ${if (estado.terminada) estado.intentos.size else estado.intentos.size + 1}/${estado.maxIntentos}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111111)
                )
                Text(
                    text = "score: ${estado.puntos}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            IconButton(onClick = { pantalla.value = Pantalla.HOME }) {
                Text("✕", fontSize = 20.sp, color = Color(0xFF111111))
            }
        }

        // Espacio fijo para los avisos ("Faltan letras", "No está en la lista"...)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            contentAlignment = Alignment.Center
        ) {
            estado.mensaje?.let { texto ->
                Text(
                    text = texto,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color(0xFF111111), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Cuadrícula de intentos x 5 letras
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (fila in 0 until estado.maxIntentos) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (columna in 0 until LONGITUD_PALABRA) {
                        val celda = estado.celda(fila, columna)
                        Ficha(
                            letra = celda.letra,
                            estado = celda.estado,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Empuja el teclado hacia abajo
        Spacer(modifier = Modifier.weight(1f))

        // Teclado QWERTY
        for ((indice, fila) in filasTeclado.withIndex()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (indice == 1) Spacer(modifier = Modifier.weight(0.5f))
                if (indice == 2) {
                    Tecla(
                        texto = "ENTER",
                        estado = Estado.VACIA,
                        onClick = { viewModel.enviar() },
                        modifier = Modifier.weight(1.5f)
                    )
                }
                for (letra in fila) {
                    Tecla(
                        texto = letra.toString(),
                        estado = estado.estadoTeclas[letra] ?: Estado.VACIA,
                        onClick = { viewModel.escribirLetra(letra) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (indice == 2) {
                    Tecla(
                        texto = "←",
                        estado = Estado.VACIA,
                        onClick = { viewModel.borrar() },
                        modifier = Modifier.weight(1.5f)
                    )
                }
                if (indice == 1) Spacer(modifier = Modifier.weight(0.5f))
            }
        }
    }

    // Resultado al terminar la partida
    if (estado.terminada) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    text = if (estado.gano) Textos.tituloGanaste(estado.idioma)
                    else Textos.tituloPerdiste(estado.idioma),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(Textos.laPalabraEra(estado.idioma, estado.secreta))
                    if (estado.gano) {
                        Text(Textos.resueltaEn(estado.idioma, estado.intentos.size))
                    }
                    // Significado de la palabra (si tiene)
                    val significado = Significados.de(estado.secreta, estado.idioma)
                    if (significado.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(Textos.significado(significado))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.nuevaPartida() }) {
                    Text(Textos.jugarOtra(estado.idioma))
                }
            },
            dismissButton = {
                TextButton(onClick = { pantalla.value = Pantalla.ESTADISTICAS }) {
                    Text(Textos.verEstadisticas(estado.idioma))
                }
            }
        )
    }
}