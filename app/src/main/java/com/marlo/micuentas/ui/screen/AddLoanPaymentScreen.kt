package com.marlo.micuentas.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marlo.micuentas.ui.components.CampoFecha
import com.marlo.micuentas.ui.theme.TextoSecundario
import com.marlo.micuentas.ui.viewmodel.AddLoanPaymentViewModel
import com.marlo.micuentas.util.Formatos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanPaymentScreen(
    onGuardado: () -> Unit,
    onVolver: () -> Unit
) {
    val viewModel: AddLoanPaymentViewModel = viewModel()

    var monto by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf(Formatos.hoy()) }
    var nota by rememberSaveable { mutableStateOf("") }
    var errorMonto by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar cobro") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Anotá el cobro que recibiste",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario
            )

            OutlinedTextField(
                value = monto,
                onValueChange = {
                    monto = it
                    errorMonto = false
                },
                label = { Text("Monto cobrado") },
                prefix = { Text("₡ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = errorMonto,
                supportingText = if (errorMonto) {
                    { Text("Ingresá un monto válido mayor a cero") }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )

            CampoFecha(
                valor = fecha,
                onSeleccionar = { fecha = it },
                etiqueta = "Fecha del cobro"
            )

            OutlinedTextField(
                value = nota,
                onValueChange = { nota = it },
                label = { Text("Nota (opcional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    val montoValido = Formatos.parsearMonto(monto)
                    if (montoValido == null || montoValido <= 0) {
                        errorMonto = true
                    } else {
                        viewModel.guardar(montoValido, fecha, nota, onGuardado)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cobro", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
