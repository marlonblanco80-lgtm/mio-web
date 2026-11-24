package com.marlo.micuentas.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prestamos")
data class Loan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val fechaLimite: Long? = null,
    val tipoInteres: String = TIPO_INTERES_PORCENTAJE,
    val interesPorcentaje: Double = 0.0,
    val interesMonto: Double = 0.0,
    val cantidadCuotas: Int? = null,
    val fechaFinalizacion: Long? = null,
    val fechaCreacion: Long = System.currentTimeMillis()
) {
    fun totalConInteres(sumaMontos: Double): Double =
        sumaMontos + if (tipoInteres == TIPO_INTERES_MONTO) {
            interesMonto
        } else {
            sumaMontos * interesPorcentaje / 100.0
        }

    fun cuotaValor(total: Double): Double {
        val n = cantidadCuotas ?: 0
        return if (n > 0) total / n else 0.0
    }
}
