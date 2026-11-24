package com.marlo.micuentas.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale

object Formatos {

    private val numero = NumberFormat.getNumberInstance(Locale("es", "CR")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun moneda(valor: Double): String = "₡ ${numero.format(valor)}"

    fun fecha(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy", Locale("es", "CR")).format(Date(millis))

    fun fechaHora(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CR")).format(Date(millis))

    fun numeroSuelto(valor: Double): String =
        String.format(Locale.US, "%.2f", valor)

    fun hoy(): Long =
        LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun normalizarInicioDia(millis: Long): Long {
        val fechaLocal = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return fechaLocal.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun diasHasta(millis: Long): Long {
        val hoy = LocalDate.now()
        val vencimiento = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return ChronoUnit.DAYS.between(hoy, vencimiento)
    }

    fun parsearMonto(texto: String): Double? =
        texto.trim().replace(",", ".").toDoubleOrNull()
}
