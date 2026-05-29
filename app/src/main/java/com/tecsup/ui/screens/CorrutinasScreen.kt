package com.tecsup.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tecsup.ui.theme.AppColors
import kotlinx.coroutines.delay

@Composable
fun CorrutinasScreen(vm: CorrutinasViewModel = viewModel()) {

    val state by vm.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Fondo)
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ── Encabezado ───────────────────────────────────────────────
        Text(
            text = "Corrutinas en Android",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.Texto
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Observa cómo las corrutinas\nliberan el hilo principal",
            fontSize = 13.sp,
            color = AppColors.Subtexto,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // ── Fila de Botones ──────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BotonAccion(
                texto = "Sin Corrutina",
                color = AppColors.Peligro,
                habilitado = !state.cargando,
                modifier = Modifier.weight(1f),
                onClick = { vm.cargarSinCorrutina() }
            )

            BotonAccion(
                texto = "Con Corrutina",
                color = AppColors.Exitoso,
                habilitado = !state.cargando,
                modifier = Modifier.weight(1f),
                onClick = { vm.cargarConCorrutina() }
            )

            BotonAccion(
                texto = "Limpiar",
                color = AppColors.Neutro,
                habilitado = !state.cargando,
                modifier = Modifier.weight(1f),
                onClick = { vm.limpiar() }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Indicador de carga ───────────────────────────────────────
        AnimatedVisibility(visible = state.cargando) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    color = AppColors.Exitoso,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.mensaje,
                    color = AppColors.Subtexto,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // ── Mensaje de resultado ─────────────────────────────────────
        AnimatedVisibility(
            visible = state.planetas.isNotEmpty(),
            enter = fadeIn(tween(300))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                EtiquetaMensaje(mensaje = state.mensaje)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // ── Lista de Planetas ────────────────────────────────────────
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(state.planetas) { index, planeta ->
                TarjetaPlaneta(planeta = planeta, indice = index)
            }
        }
    }
}

// ── Componente: Botón reutilizable ───────────────────────────────────
@Composable
private fun BotonAccion(
    texto: String,
    color: Color,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            disabledContainerColor = color.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(48.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Text(
            text = texto,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

// ── Componente: Etiqueta de resultado ────────────────────────────────
@Composable
private fun EtiquetaMensaje(mensaje: String) {
    val esConCorrutina = mensaje.contains("CON")
    val color = if (esConCorrutina) AppColors.Exitoso else AppColors.Peligro

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = mensaje,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            textAlign = TextAlign.Center
        )
    }
}

// ── Componente: Tarjeta con animación escalonada ─────────────────────
@Composable
private fun TarjetaPlaneta(planeta: Planeta, indice: Int) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(planeta) {
        delay(indice * 80L)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(300)) + slideInVertically(
            animationSpec = tween(300),
            initialOffsetY = { it / 2 }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AppColors.Tarjeta)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppColors.Superficie),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${indice + 1}",
                    color = AppColors.Subtexto,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = planeta.nombre,
                    color = AppColors.Texto,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = planeta.descripcion,
                    color = AppColors.Subtexto,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}