package com.marlo.micuentas.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marlo.micuentas.data.Debt
import com.marlo.micuentas.data.MontoDeuda
import com.marlo.micuentas.data.Payment
import com.marlo.micuentas.data.TIPO_INTERES_MONTO
import com.marlo.micuentas.data.TIPO_INTERES_PORCENTAJE
import com.marlo.micuentas.ui.components.ChipVencimiento
import com.marlo.micuentas.ui.theme.RojoDeuda
import com.marlo.micuentas.ui.theme.TextoSecundario
import com.marlo.micuentas.ui.theme.VerdeFondo
import com.marlo.micuentas.ui.theme.VerdeOscuro
import com.marlo.micuentas.ui.viewmodel.DebtDetailUiState
import com.marlo.micuentas.ui.viewmodel.DebtDetailViewModel
import com.marlo.micuentas.util.Formatos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtDetailScreen(
    onVolver: () -> Unit,
    onNuevoAbono: (Long) -> Unit,
    onEditar: (Long) -> Unit
) {
    val viewModel: DebtDetailViewModel = viewModel()
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarDialogoBorrar by remember { mutableStateOf(false) }

    val deuda = estado.deuda

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(deuda?.nombre ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (deuda != null) {
                        IconButton(onClick = { onEditar(deuda.id) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { mostrarDialogoBorrar = true }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Eliminar", tint = RojoDeuda)
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (deuda != null && deuda.fechaFinalizacion == null) {
                FloatingActionButton(onClick = { onNuevoAbono(deuda.id) }) {
                    Icon(Icons.Default.Add, contentDescription = "Nuevo abono")
                }
            }
        }
    ) { padding ->
        if (deuda == null) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "montos") {
                    TarjetaMontos(deuda, estado.montos, estado.totalDeuda)
                }
                item(key = "resumen") {
                    TarjetaResumenDeuda(estado)
                }
                if (deuda.fechaFinalizacion != null) {
                    item(key = "pagada") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = VerdeFondo,
                                contentColor = VerdeOscuro
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = VerdeOscuro
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "¡Deuda pagada!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Finalizaste esta deuda el " +
                                            Formatos.fechaHora(deuda.fechaFinalizacion),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
                item(key = "titulo_historial") {
                    Text(
                        "Historial de abonos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (estado.abonos.isEmpty()) {
                    item(key = "sin_abonos") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Outlined.Payments,
                                contentDescription = null,
                                modifier = Modifier.padding(bottom = 8.dp),
                                tint = TextoSecundario
                            )
                            Text(
                                "Todavía no hiciste ningún abono",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoSecundario
                            )
                            if (deuda.fechaFinalizacion == null) {
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = { onNuevoAbono(deuda.id) }) {
                                    Text("Registrar primer abono")
                                }
                            }
                        }
                    }
                } else {
                    items(estado.abonos, key = { it.id }) { abono ->
                        FilaAbono(abono = abono, onEliminar = { viewModel.eliminarAbono(abono) })
                    }
                }
            }
        }
    }

    if (mostrarDialogoBorrar && deuda != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoBorrar = false },
            title = { Text("¿Eliminar esta deuda?") },
            text = {
                Text(
                    "Se borrará la deuda con ${deuda.nombre}, todos sus montos y abonos. " +
                        "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoBorrar = false
                        viewModel.eliminarDeuda()
                        onVolver()
                    }
                ) {
                    Text("Eliminar", color = RojoDeuda, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoBorrar = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaMontos(deuda: Debt, montos: List<MontoDeuda>, totalDeuda: Double) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Montos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                ChipVencimiento(deuda, totalDeuda)
            }
            Spacer(Modifier.height(8.dp))
            montos.forEach { monto ->
                FilaMontoDeuda(monto)
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            val resumenInteres = if (deuda.tipoInteres == TIPO_INTERES_MONTO && deuda.interesMonto > 0) {
                " + ${Formatos.moneda(deuda.interesMonto)} de interés"
            } else if (deuda.tipoInteres == TIPO_INTERES_PORCENTAJE && deuda.interesPorcentaje > 0) {
                " + ${Formatos.numeroSuelto(deuda.interesPorcentaje)}% de interés"
            } else {
                ""
            }
            val nCuotas = deuda.cantidadCuotas ?: 0
            val resumenCuotas = if (nCuotas > 0) {
                " · $nCuotas cuotas de ${Formatos.moneda(deuda.cuotaValor(totalDeuda))}"
            } else {
                ""
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Total de la deuda",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    Formatos.moneda(totalDeuda),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "$resumenInteres$resumenCuotas".trim(),
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario
            )
        }
    }
}

@Composable
private fun FilaMontoDeuda(monto: MontoDeuda) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                monto.descripcion.ifBlank { "Monto" },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                Formatos.moneda(monto.montoBase),
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            Formatos.moneda(monto.montoBase),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TarjetaResumenDeuda(estado: DebtDetailUiState) {
    val saldo = estado.saldoPendiente
    val progreso = estado.progreso
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Saldo pendiente", style = MaterialTheme.typography.labelMedium)
            Text(
                Formatos.moneda(saldo),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = if (saldo > 0) RojoDeuda else VerdeOscuro
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total deuda", style = MaterialTheme.typography.labelMedium)
                    Text(
                        Formatos.moneda(estado.totalDeuda),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Abonado", style = MaterialTheme.typography.labelMedium)
                    Text(
                        Formatos.moneda(estado.totalAbonado),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = VerdeOscuro
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaAbono(abono: Payment, onEliminar: (Payment) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    Formatos.moneda(abono.monto),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = VerdeOscuro
                )
                Text(
                    Formatos.fecha(abono.fecha),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
                if (abono.nota.isNotBlank()) {
                    Text(abono.nota, style = MaterialTheme.typography.bodyMedium)
                }
            }
            IconButton(onClick = { onEliminar(abono) }) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "Eliminar abono",
                    tint = RojoDeuda
                )
            }
        }
    }
}
