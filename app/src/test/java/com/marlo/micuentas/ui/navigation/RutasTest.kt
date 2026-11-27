package com.marlo.micuentas.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class RutasTest {

    @Test
    fun `rutas de deudas llevan el identificador`() {
        assertEquals("detalle/12", Rutas.detalle(12))
        assertEquals("editar_deuda/12", Rutas.editar(12))
        assertEquals("nuevo_abono/12", Rutas.abono(12))
    }

    @Test
    fun `rutas de prestamos llevan el identificador`() {
        assertEquals("detalle_prestamo/7", Rutas.detallePrestamo(7))
        assertEquals("editar_prestamo/7", Rutas.editarPrestamo(7))
        assertEquals("nuevo_cobro/7", Rutas.cobro(7))
    }

    @Test
    fun `las rutas con id coinciden con el patron declarado`() {
        assertEquals("detalle/{debtId}", Rutas.DETALLE_CON_ID)
        assertEquals("editar_deuda/{debtId}", Rutas.EDITAR_CON_ID)
        assertEquals("nuevo_abono/{debtId}", Rutas.ABONO_CON_ID)
        assertEquals("detalle_prestamo/{loanId}", Rutas.DETALLE_PRESTAMO_CON_ID)
        assertEquals("editar_prestamo/{loanId}", Rutas.EDITAR_PRESTAMO_CON_ID)
        assertEquals("nuevo_cobro/{loanId}", Rutas.COBRO_CON_ID)
    }
}
