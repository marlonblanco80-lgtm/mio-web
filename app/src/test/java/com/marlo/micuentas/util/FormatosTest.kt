package com.marlo.micuentas.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class FormatosTest {

    private fun millisLocal(
        anio: Int,
        mes: Int,
        dia: Int,
        hora: Int = 0,
        minuto: Int = 0
    ): Long = Calendar.getInstance().apply {
        clear()
        set(anio, mes - 1, dia, hora, minuto, 0)
    }.timeInMillis

    @Test
    fun `moneda usa colones con dos decimales`() {
        assertEquals("₡ 0,00", Formatos.moneda(0.0))
        assertEquals("₡ 12,50", Formatos.moneda(12.5))
    }

    @Test
    fun `fecha y hora se muestran en espanol`() {
        val millis = millisLocal(2026, 1, 15, 14, 5)
        assertEquals("15/01/2026", Formatos.fecha(millis))
        assertEquals("15/01/2026 14:05", Formatos.fechaHora(millis))
    }

    @Test
    fun `numero suelto siempre lleva dos decimales`() {
        assertEquals("12.30", Formatos.numeroSuelto(12.3))
    }

    @Test
    fun `parsear monto acepta coma decimal e ignora espacios`() {
        assertEquals(1234.5, Formatos.parsearMonto("1234,50") ?: -1.0, 0.0)
        assertEquals(42.0, Formatos.parsearMonto(" 42 ") ?: -1.0, 0.0)
        assertNull(Formatos.parsearMonto("abc"))
    }

    @Test
    fun `normalizar inicio de dia deja la hora en cero`() {
        val mediodia = millisLocal(2026, 6, 20, 12, 30)
        assertEquals(millisLocal(2026, 6, 20), Formatos.normalizarInicioDia(mediodia))
    }

    @Test
    fun `dias hasta cuenta la diferencia de fechas`() {
        val hoy = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val manana = (hoy.clone() as Calendar).apply { add(Calendar.DATE, 1) }.timeInMillis
        val ayer = (hoy.clone() as Calendar).apply { add(Calendar.DATE, -1) }.timeInMillis
        assertEquals(1L, Formatos.diasHasta(manana))
        assertEquals(-1L, Formatos.diasHasta(ayer))
    }
}
