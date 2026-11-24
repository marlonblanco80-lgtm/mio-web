package com.marlo.micuentas.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marlo.micuentas.data.Debt
import com.marlo.micuentas.data.LoanAmount
import com.marlo.micuentas.data.TIPO_INTERES_MONTO
import com.marlo.micuentas.data.TIPO_INTERES_PORCENTAJE
import com.marlo.micuentas.ui.theme.RojoDeuda
import com.marlo.micuentas.ui.theme.TextoSecundario
import com.marlo.micuentas.ui.viewmodel.AddLoanViewModel
import com.marlo.micuentas.util.Formatos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanScreen(
    onGuardado: () -> Unit,
    onVolver: () -> Unit
) {
    val viewModel: AddLoanViewModel = viewModel()
    val prestamoExistente by viewModel.prestamo.collectAsStateWithLifecycle()
    val montosExistentes by viewModel.montos.collectAsStateWithLifecycle()

    var nombre by rememberSaveable { mutableStateOf("") }
    var fechaLimite by rememberSaveable { mutableStateOf<Long?>(null) }
    var tipoInteres by rememberSaveable { mutableStateOf(TIPO_INTERES_PORCENTAJE) }
    var interes by rememberSaveable { mutableStateOf("") }
    var cuotas by rememberSaveable { mutableStateOf("") }
    var esEdicion by rememberSaveable { mutableStateOf(false) }
    var montosCargados by rememberSaveable { mutableStateOf(false) }
    var errorNombre by rememberSaveable { mutableStateOf(false) }
    var mostrarErrores by rememberSaveable { mutableStateOf(false) }

    val montos = remember { mutableStateListOf(MontoForm()) }

    LaunchedEffect(prestamoExistente) {
        val prestamo = prestamoExistente ?: return@LaunchedEffect
        if (!esEdicion) {
            esEdicion = true
            nombre = prestamo.nombre
            fechaLimite = prestamo.fechaLimite
            tipoInteres = prestamo.tipoInteres
            val valorInteres = if (prestamo.tipoInteres == TIPO_INTERES_MONTO) {
                prestamo.interesMonto
            } else {
                prestamo.interesPorcentaje
            }
            interes = if (valorInteres == 0.0) "" else Formatos.numeroSuelto(valorInteres)
            cuotas = prestamo.cantidadCuotas?.toString() ?: ""
        }
    }

    LaunchedEffect(montosExistentes) {
        if (prestamoExistente != null && !montosCargados) {
            montos.clear()
            if (montosExistentes.isEmpty()) {
                montos.add(MontoForm())
            } else {
                montosExistentes.forEach {
                    montos.add(
                        MontoForm(
                            descripcion = it.descripcion,
                            base = Formatos.numeroSuelto(it.montoBase)
                        )
                    )
                }
            }
            montosCargados = true
        }
    }

    val sumaMontos = montos.sumOf { Formatos.parsearMonto(it.base) ?: 0.0 }
    val interesValor = Formatos.parsearMonto(interes) ?: 0.0
    val esMontoFijo = tipoInteres == TIPO_INTERES_MONTO
    val totalPrestamo = Debt(
        nombre = "",
        tipoInteres = tipoInteres,
        interesPorcentaje = if (esMontoFijo) 0.0 else interesValor,
        interesMonto = if (esMontoFijo) interesValor else 0.0
    ).totalConInteres(sumaMontos)
    val cuotaNumero = cuotas.trim().toIntOrNull() ?: 0
    val cuotaValor = if (cuotaNumero > 0) totalPrestamo / cuotaNumero else 0.0
    val interesInvalido = mostrarErrores && interesValor < 0
    val cuotasInvalido = mostrarErrores &&
        cuotas.isNotBlank() && cuotaNumero <= 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esEdicion) "Editar préstamo" else "Nuevo préstamo") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        errorNombre = false
                    },
                    label = { Text("¿A quién le prestaste?") },
                    singleLine = true,
                    isError = errorNombre,
                    supportingText = if (errorNombre) {
                        { Text("Escribí el nombre de la persona") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    "Montos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Cargá cada monto que prestaste por separado. Se suman todas para " +
                        "armar el total del préstamo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
            }

            items(montos.size) { indice ->
                FilaMonto(
                    monto = montos[indice],
                    indice = indice,
                    esUnica = montos.size == 1,
                    mostrarErrores = mostrarErrores,
                    onCambiar = { montos[indice] = it },
                    onEliminar = { montos.removeAt(indice) }
                )
            }

            item {
                TextButton(
                    onClick = { montos.add(MontoForm()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Agregar otro monto")
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Interés y cuotas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "El interés se aplica al total de todos los montos juntos. " +
                                "Las cuotas son opcionales.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = tipoInteres == TIPO_INTERES_PORCENTAJE,
                                onClick = { tipoInteres = TIPO_INTERES_PORCENTAJE },
                                label = { Text("% Porcentaje") }
                            )
                            FilterChip(
                                selected = tipoInteres == TIPO_INTERES_MONTO,
                                onClick = { tipoInteres = TIPO_INTERES_MONTO },
                                label = { Text("₡ Monto fijo") }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = interes,
                                onValueChange = { interes = it },
                                label = {
                                    Text(
                                        if (esMontoFijo) "Interés ₡ (monto fijo)"
                                        else "Interés %"
                                    )
                                },
                                prefix = if (esMontoFijo) {
                                    { Text("₡ ") }
                                } else null,
                                suffix = if (!esMontoFijo) {
                                    { Text("%") }
                                } else null,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = interesInvalido,
                                supportingText = if (interesInvalido) {
                                    { Text("Sin negativos") }
                                } else null,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                value = cuotas,
                                onValueChange = { cuotas = it },
                                label = { Text("Cuotas") },
                                placeholder = { Text("Opcional") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = cuotasInvalido,
                                supportingText = if (cuotasInvalido) {
                                    { Text("Número mayor a 0") }
                                } else null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Total del préstamo",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                Formatos.moneda(totalPrestamo),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            if (cuotaNumero > 0) {
                                "${Formatos.moneda(sumaMontos)} + interés" +
                                    " · $cuotaNumero cuotas de ${Formatos.moneda(cuotaValor)}"
                            } else {
                                "${Formatos.moneda(sumaMontos)} + interés"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        mostrarErrores = true
                        errorNombre = nombre.isBlank()
                        val montosValidos = montos.isNotEmpty() && montos.all { it.esValido }
                        if (nombre.isNotBlank() && montosValidos && interesValor >= 0 && !cuotasInvalido) {
                            viewModel.guardar(
                                nombre = nombre,
                                fechaLimite = fechaLimite,
                                tipoInteres = tipoInteres,
                                interesPorcentaje = if (esMontoFijo) 0.0 else interesValor,
                                interesMonto = if (esMontoFijo) interesValor else 0.0,
                                cantidadCuotas = cuotas.trim()
                                    .toIntOrNull()
                                    ?.takeIf { c -> c > 0 },
                                montos = montos.map {
                                    LoanAmount(
                                        descripcion = it.descripcion.trim(),
                                        montoBase = Formatos.parsearMonto(it.base)!!
                                    )
                                },
                                onGuardado = onGuardado
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (esEdicion) "Guardar cambios" else "Guardar préstamo",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaMonto(
    monto: MontoForm,
    indice: Int,
    esUnica: Boolean,
    mostrarErrores: Boolean,
    onCambiar: (MontoForm) -> Unit,
    onEliminar: () -> Unit
) {
    val baseInvalida = mostrarErrores && (Formatos.parsearMonto(monto.base) ?: 0.0) <= 0

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Monto ${indice + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (!esUnica) {
                    IconButton(onClick = onEliminar) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "Quitar monto",
                            tint = RojoDeuda
                        )
                    }
                }
            }
            OutlinedTextField(
                value = monto.descripcion,
                onValueChange = { onCambiar(monto.copy(descripcion = it)) },
                label = { Text("Descripción (ej: Cartera 1, Cartera 2)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = monto.base,
                onValueChange = { onCambiar(monto.copy(base = it)) },
                label = { Text("Monto") },
                prefix = { Text("₡ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = baseInvalida,
                supportingText = if (baseInvalida) {
                    { Text("Ingresá un monto válido") }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
