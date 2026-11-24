package com.marlo.micuentas.data

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class DebtWithTotals(
    @Embedded val debt: Debt,
    @ColumnInfo(name = "sumaMontos") val sumaMontos: Double,
    @ColumnInfo(name = "cantidadMontos") val cantidadMontos: Int,
    @ColumnInfo(name = "totalAbonado") val totalAbonado: Double,
    @ColumnInfo(name = "cantidadAbonos") val cantidadAbonos: Int
) {
    val totalDeuda: Double get() = debt.totalConInteres(sumaMontos)

    val saldoPendiente: Double get() = totalDeuda - totalAbonado

    val progreso: Float
        get() = if (totalDeuda > 0) {
            (totalAbonado / totalDeuda).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
}
