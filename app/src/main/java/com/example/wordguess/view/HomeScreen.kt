package com.example.wordguess.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordguess.Estado
import com.example.wordguess.Pantalla
import com.example.wordguess.model.Dificultad
import com.example.wordguess.model.Idioma
import com.example.wordguess.viewmodel.HomeViewModel
import com.example.wordguess.viewmodel.JuegoViewModel

@Composable
fun HomeScreen(pantalla: MutableState<Pantalla>) {
    val viewModel: HomeViewModel = viewModel()
    val juegoViewModel: JuegoViewModel = viewModel()
    val ajustes by viewModel.ajustes.collectAsState()
    var mostrarAjustes by remember { mutableStateOf(false) }

    // Letras decorativas del logo
    val logo = listOf(
        'G' to Estado.CORRECTA,
        'U' to Estado.PRESENTE,
        'E' to Estado.AUSENTE,
        'S' to Estado.CORRECTA,
        'S' to Estado.PRESENTE
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((letra, estado) in logo) {
                Ficha(letra = letra, estado = estado, modifier = Modifier.size(48.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = viewModel.nombreJuego,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111111)
        )
        Text(viewModel.descripcion, fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(40.dp))

        // play: empieza una partida nueva con los ajustes guardados
        Button(
            onClick = {
                juegoViewModel.nuevaPartida()
                pantalla.value = Pantalla.JUEGO
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111111))
        ) {
            Text("play", color = Color.White, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { pantalla.value = Pantalla.ESTADISTICAS },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("statistics", color = Color(0xFF111111), fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { mostrarAjustes = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("difficulty / language", color = Color(0xFF111111), fontSize = 16.sp)
        }
    }

    if (mostrarAjustes) {
        AlertDialog(
            onDismissRequest = { mostrarAjustes = false },
            title = { Text("difficulty / language", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("difficulty", color = Color.Gray, fontSize = 13.sp)
                    OpcionAjuste(
                        texto = "easy (6 attempts)",
                        seleccionada = ajustes.dificultad == Dificultad.FACIL,
                        onClick = { viewModel.cambiarDificultad(Dificultad.FACIL) }
                    )
                    OpcionAjuste(
                        texto = "medium (5 attempts)",
                        seleccionada = ajustes.dificultad == Dificultad.MEDIO,
                        onClick = { viewModel.cambiarDificultad(Dificultad.MEDIO) }
                    )
                    OpcionAjuste(
                        texto = "hard (4 attempts)",
                        seleccionada = ajustes.dificultad == Dificultad.DIFICIL,
                        onClick = { viewModel.cambiarDificultad(Dificultad.DIFICIL) }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("word language", color = Color.Gray, fontSize = 13.sp)
                    OpcionAjuste(
                        texto = "español",
                        seleccionada = ajustes.idioma == Idioma.ES,
                        onClick = { viewModel.cambiarIdioma(Idioma.ES) }
                    )
                    OpcionAjuste(
                        texto = "english",
                        seleccionada = ajustes.idioma == Idioma.EN,
                        onClick = { viewModel.cambiarIdioma(Idioma.EN) }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarAjustes = false }) { Text("done") }
            }
        )
    }
}

// Botón de opción: relleno si está seleccionada, con borde si no
@Composable
private fun OpcionAjuste(texto: String, seleccionada: Boolean, onClick: () -> Unit) {
    if (seleccionada) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111111))
        ) {
            Text(texto, color = Color.White)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(texto, color = Color(0xFF111111))
        }
    }
}