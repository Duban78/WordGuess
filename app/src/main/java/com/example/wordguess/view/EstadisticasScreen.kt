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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordguess.Estado
import com.example.wordguess.Pantalla
import com.example.wordguess.model.Logro
import com.example.wordguess.viewmodel.EstadisticasViewModel

@Composable
fun EstadisticasScreen(pantalla: MutableState<Pantalla>) {
    val viewModel: EstadisticasViewModel = viewModel()
    val datos by viewModel.estadisticas.collectAsState()
    var confirmarReinicio by remember { mutableStateOf(false) }
    val maximo = datos.distribucion.maxOrNull() ?: 0

    // Cuántos logros lleva desbloqueados
    val logros = datos.logros
    var desbloqueados = 0
    for (logro in logros) {
        if (logro.desbloqueado) desbloqueados++
    }

    // Al abrir la pantalla se leen los datos más recientes
    LaunchedEffect(Unit) { viewModel.recargar() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()   // evita que quede debajo de las barras del sistema
            .padding(24.dp)
    ) {
        Text(
            text = "statistics",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111111),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Cuatro cuadros: partidas, porcentaje de victorias y rachas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CuadroEstadistica("${datos.partidasJugadas}", "games played", Modifier.weight(1f))
            CuadroEstadistica("${datos.porcentajeVictorias}%", "win rate", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CuadroEstadistica("${datos.rachaActual}", "current streak", Modifier.weight(1f))
            CuadroEstadistica("${datos.mejorRacha}", "best streak", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Zona que se puede deslizar: distribución de intentos y logros
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text("guess distribution", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            for ((indice, cantidad) in datos.distribucion.withIndex()) {
                FilaDistribucion(numero = indice + 1, cantidad = cantidad, maximo = maximo)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "achievements  $desbloqueados/${logros.size}",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            for (logro in logros) {
                FilaLogro(logro)
            }
        }

        TextButton(
            onClick = { confirmarReinicio = true },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("reset statistics", color = Color.Gray)
        }

        Button(
            onClick = { pantalla.value = Pantalla.HOME },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111111))
        ) {
            Text("back", color = Color.White)
        }
    }

    if (confirmarReinicio) {
        AlertDialog(
            onDismissRequest = { confirmarReinicio = false },
            title = { Text("reset statistics?", fontWeight = FontWeight.Bold) },
            text = { Text("This will delete all your saved games and streaks.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.reiniciar()
                    confirmarReinicio = false
                }) { Text("reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarReinicio = false }) { Text("cancel") }
            }
        )
    }
}

// Una fila de la distribución: número de intento, barra y cantidad
@Composable
private fun FilaDistribucion(numero: Int, cantidad: Int, maximo: Int) {
    // La barra más larga es la del máximo; las demás son proporcionales (mínimo 5% para que se vean)
    val fraccion = if (maximo == 0) 0.05f else (cantidad.toFloat() / maximo).coerceAtLeast(0.05f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("$numero", fontSize = 14.sp, color = Color(0xFF111111), modifier = Modifier.width(24.dp))
        Box(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraccion)
                    .height(20.dp)
                    .background(colorDeEstado(Estado.CORRECTA), RoundedCornerShape(4.dp))
            )
        }
        Text(
            text = "$cantidad",
            fontSize = 14.sp,
            color = Color(0xFF111111),
            textAlign = TextAlign.End,
            modifier = Modifier.width(32.dp)
        )
    }
}

// Una fila de logro: cuadro verde con ✓ si está desbloqueado, gris si no
@Composable
private fun FilaLogro(logro: Logro) {
    val colorCuadro = if (logro.desbloqueado) colorDeEstado(Estado.CORRECTA) else Color(0xFFD3D6DA)
    val colorNombre = if (logro.desbloqueado) Color(0xFF111111) else Color(0xFF9A9A9A)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(colorCuadro, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (logro.desbloqueado) {
                Text("✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(logro.nombre, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colorNombre)
            Text(logro.descripcion, fontSize = 12.sp, color = Color.Gray)
        }
    }
}