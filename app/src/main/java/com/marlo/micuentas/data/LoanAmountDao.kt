package com.marlo.micuentas.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanAmountDao {

    @Insert
    suspend fun insertAll(montos: List<LoanAmount>)

    @Query("SELECT * FROM montos_prestamo WHERE loanId = :loanId ORDER BY id ASC")
    fun observeByLoan(loanId: Long): Flow<List<LoanAmount>>

    @Query("SELECT * FROM montos_prestamo WHERE loanId = :loanId ORDER BY id ASC")
    suspend fun getByLoan(loanId: Long): List<LoanAmount>

    @Query("DELETE FROM montos_prestamo WHERE loanId = :loanId")
    suspend fun deleteByLoan(loanId: Long)

    @Query("SELECT COALESCE(SUM(montoBase), 0) FROM montos_prestamo WHERE loanId = :loanId")
    suspend fun sumaMontos(loanId: Long): Double
}
