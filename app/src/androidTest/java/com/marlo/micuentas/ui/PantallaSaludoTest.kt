package com.marlo.micuentas.ui

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.marlo.micuentas.ui.screen.SplashScreen
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PantallaSaludoTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext
    private val preferencias = contexto.getSharedPreferences("perfil", Context.MODE_PRIVATE)

    @After
    fun limpiar() {
        preferencias.edit().clear().apply()
    }

    @Test
    fun saludoMuestraElNombreDeLaApp() {
        composeRule.setContent { SplashScreen(onTerminado = {}) }
        composeRule.onNodeWithText("Mi Cuentas").assertExists()
    }

    @Test
    fun saludoSinNombreMuestraBienvenidaGenerica() {
        preferencias.edit().putString("nombre", "").apply()
        composeRule.setContent { SplashScreen(onTerminado = {}) }
        composeRule.onNodeWithText("¡Bienvenido! Controlá tus cuentas y deudas").assertExists()
    }

    @Test
    fun saludoConNombreMuestraBienvenidaPersonalizada() {
        preferencias.edit().putString("nombre", "Ana").apply()
        composeRule.setContent { SplashScreen(onTerminado = {}) }
        composeRule.onNodeWithText("¡Hola, Ana! Bienvenido a tu espacio de cuentas").assertExists()
    }

    @Test
    fun saludoTerminaDespuesDeLaAnimacion() {
        var terminado = false
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { SplashScreen(onTerminado = { terminado = true }) }
        composeRule.mainClock.advanceTimeBy(2600)
        composeRule.waitForIdle()
        assert(terminado)
    }
}
