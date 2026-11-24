package com.marlo.micuentas.ui.screen

import android.content.Context
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marlo.micuentas.ui.theme.VerdeFondo
import com.marlo.micuentas.ui.theme.VerdeOscuro
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTerminado: () -> Unit) {
    val contexto = LocalContext.current
    val nombre = remember {
        contexto.getSharedPreferences("perfil", Context.MODE_PRIVATE)
            .getString("nombre", "")?.trim().orEmpty()
    }

    var inicio by remember { mutableStateOf(false) }
    val escala by animateFloatAsState(
        targetValue = if (inicio) 1f else 0.5f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "escala"
    )
    val opacidad by animateFloatAsState(
        targetValue = if (inicio) 1f else 0f,
        animationSpec = tween(900),
        label = "opacidad"
    )

    LaunchedEffect(Unit) {
        inicio = true
        delay(2500)
        onTerminado()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VerdeFondo),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .graphicsLayer {
                    scaleX = escala
                    scaleY = escala
                    alpha = opacidad
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Outlined.AccountBalanceWallet,
                contentDescription = null,
                modifier = Modifier.size(110.dp),
                tint = VerdeOscuro
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "Mi Cuentas",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = VerdeOscuro
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (nombre.isNotEmpty()) {
                    "¡Hola, $nombre! Bienvenido a tu espacio de cuentas"
                } else {
                    "¡Bienvenido! Controlá tus cuentas y deudas"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = VerdeOscuro,
                textAlign = TextAlign.Center
            )
        }
    }
}
