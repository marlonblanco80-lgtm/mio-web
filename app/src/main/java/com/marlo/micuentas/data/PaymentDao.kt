package com.marlo.micuentas.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Insert
    suspend fun insert(payment: Payment): Long

    @Insert
    suspend fun insertAll(payments: List<Payment>)

    @Delete
    suspend fun delete(payment: Payment)

    @Query("DELETE FROM abonos WHERE debtId = :debtId")
    suspend fun deleteByDebt(debtId: Long)

    @Query("SELECT * FROM abonos WHERE debtId = :debtId ORDER BY fecha DESC")
    fun observeByDebt(debtId: Long): Flow<List<Payment>>

    @Query("SELECT * FROM abonos WHERE debtId = :debtId ORDER BY fecha DESC")
    suspend fun getByDebt(debtId: Long): List<Payment>

    @Query("SELECT COALESCE(SUM(monto), 0) FROM abonos WHERE debtId = :debtId")
    suspend fun totalAbonado(debtId: Long): Double
}
