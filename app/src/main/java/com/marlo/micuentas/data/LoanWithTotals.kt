package com.marlo.micuentas.data

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class LoanWithTotals(
    @Embedded val loan: Loan,
    @ColumnInfo(name = "sumaMontos") val sumaMontos: Double,
    @ColumnInfo(name = "cantidadMontos") val cantidadMontos: Int,
    @ColumnInfo(name = "totalCobrado") val totalCobrado: Double,
    @ColumnInfo(name = "cantidadCobros") val cantidadCobros: Int
) {
    val totalPrestamo: Double get() = loan.totalConInteres(sumaMontos)

    val saldoPendiente: Double get() = totalPrestamo - totalCobrado

    val progreso: Float
        get() = if (totalPrestamo > 0) {
            (totalCobrado / totalPrestamo).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
}
