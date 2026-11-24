package com.marlo.micuentas.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanPaymentDao {

    @Insert
    suspend fun insert(payment: LoanPayment): Long

    @Insert
    suspend fun insertAll(payments: List<LoanPayment>)

    @Delete
    suspend fun delete(payment: LoanPayment)

    @Query("DELETE FROM cobros WHERE loanId = :loanId")
    suspend fun deleteByLoan(loanId: Long)

    @Query("SELECT * FROM cobros WHERE loanId = :loanId ORDER BY fecha DESC")
    fun observeByLoan(loanId: Long): Flow<List<LoanPayment>>

    @Query("SELECT * FROM cobros WHERE loanId = :loanId ORDER BY fecha DESC")
    suspend fun getByLoan(loanId: Long): List<LoanPayment>

    @Query("SELECT COALESCE(SUM(monto), 0) FROM cobros WHERE loanId = :loanId")
    suspend fun totalCobrado(loanId: Long): Double
}
