package com.marlo.micuentas.ui.screen

import com.marlo.micuentas.util.Formatos

data class MontoForm(
    val descripcion: String = "",
    val base: String = ""
) {
    val esValido: Boolean
        get() = (Formatos.parsearMonto(base) ?: 0.0) > 0
}
