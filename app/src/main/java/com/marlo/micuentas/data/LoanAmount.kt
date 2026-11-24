package com.marlo.micuentas.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "montos_prestamo",
    foreignKeys = [
        ForeignKey(
            entity = Loan::class,
            parentColumns = ["id"],
            childColumns = ["loanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("loanId")]
)
data class LoanAmount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loanId: Long = 0,
    val descripcion: String = "",
    val montoBase: Double
)
