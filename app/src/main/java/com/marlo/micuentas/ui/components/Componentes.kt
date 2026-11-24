package com.marlo.micuentas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.marlo.micuentas.data.Debt
import com.marlo.micuentas.ui.theme.RojoDeuda
import com.marlo.micuentas.ui.theme.TextoSecundario
import com.marlo.micuentas.ui.theme.VerdeOscuro
import com.marlo.micuentas.util.Formatos
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

sealed interface EstadoVencimiento {
    data object Pagada : EstadoVencimiento
    data object Vencida : EstadoVencimiento
    data object VenceHoy : EstadoVencimiento
    data class PorVencer(val dias: Long) : EstadoVencimiento
    data object SinFecha : EstadoVencimiento
}

fun estadoVencimiento(deuda: Debt, saldo: Double): EstadoVencimiento {
    if (saldo <= 0.0) return EstadoVencimiento.Pagada
    val limite = deuda.fechaLimite ?: return EstadoVencimiento.SinFecha
    val vencimiento = Instant.ofEpochMilli(limite).atZone(ZoneId.systemDefault()).toLocalDate()
    val dias = ChronoUnit.DAYS.between(LocalDate.now(), vencimiento)
    return when {
        dias < 0 -> EstadoVencimiento.Vencida
        dias == 0L -> EstadoVencimiento.VenceHoy
        else -> EstadoVencimiento.PorVencer(dias)
    }
}

@Composable
fun ChipVencimiento(deuda: Debt, saldo: Double, modifier: Modifier = Modifier) {
    val estado = estadoVencimiento(deuda, saldo)
    val texto: String
    val color: Color
    val icono: ImageVector

    when (estado) {
        is EstadoVencimiento.Pagada -> {
            texto = "Pagada"
            color = VerdeOscuro
            icono = Icons.Outlined.CheckCircle
        }
        is EstadoVencimiento.Vencida -> {
            texto = "Vencida"
            color = RojoDeuda
            icono = Icons.Outlined.Warning
        }
        is EstadoVencimiento.VenceHoy -> {
            texto = "Vence hoy"
            color = RojoDeuda
            icono = Icons.Outlined.Warning
        }
        is EstadoVencimiento.PorVencer -> {
            texto = if (estado.dias == 1L) "Falta 1 día" else "Faltan ${estado.dias} días"
            color = TextoSecundario
            icono = Icons.Outlined.Event
        }
        is EstadoVencimiento.SinFecha -> {
            texto = "Sin fecha límite"
            color = TextoSecundario
            icono = Icons.Outlined.Schedule
        }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icono,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = color
        )
        Spacer(Modifier.width(4.dp))
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoFecha(
    valor: Long?,
    onSeleccionar: (Long) -> Unit,
    etiqueta: String = "Fecha",
    modifier: Modifier = Modifier
) {
    var mostrar by remember { mutableStateOf(false) }
    val texto = valor?.let { Formatos.fecha(it) } ?: "Sin seleccionar"

    OutlinedTextField(
        value = texto,
        onValueChange = {},
        readOnly = true,
        label = { Text(etiqueta) },
        trailingIcon = {
            IconButton(onClick = { mostrar = true }) {
                Icon(Icons.Outlined.Event, contentDescription = "Elegir fecha")
            }
        },
        modifier = modifier.fillMaxWidth()
    )

    if (mostrar) {
        val estadoCalendario = rememberDatePickerState(initialSelectedDateMillis = valor)
        DatePickerDialog(
            onDismissRequest = { mostrar = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        estadoCalendario.selectedDateMillis?.let {
                            onSeleccionar(Formatos.normalizarInicioDia(it))
                        }
                        mostrar = false
                    }
                ) { Text("Listo") }
            },
            dismissButton = {
                TextButton(onClick = { mostrar = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estadoCalendario)
        }
    }
}
