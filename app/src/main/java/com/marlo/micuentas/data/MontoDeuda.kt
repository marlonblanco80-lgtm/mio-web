package com.marlo.micuentas.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val TIPO_INTERES_PORCENTAJE = "PORCENTAJE"
const val TIPO_INTERES_MONTO = "MONTO"

@Entity(
    tableName = "montos_deuda",
    foreignKeys = [
        ForeignKey(
            entity = Debt::class,
            parentColumns = ["id"],
            childColumns = ["debtId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("debtId")]
)
data class MontoDeuda(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val debtId: Long = 0,
    val descripcion: String = "",
    val montoBase: Double
)
