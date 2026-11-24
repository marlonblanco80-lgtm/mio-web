package com.marlo.micuentas.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MontoDao {

    @Insert
    suspend fun insertAll(montos: List<MontoDeuda>)

    @Query("SELECT * FROM montos_deuda WHERE debtId = :debtId ORDER BY id ASC")
    fun observeByDebt(debtId: Long): Flow<List<MontoDeuda>>

    @Query("SELECT * FROM montos_deuda WHERE debtId = :debtId ORDER BY id ASC")
    suspend fun getByDebt(debtId: Long): List<MontoDeuda>

    @Query("DELETE FROM montos_deuda WHERE debtId = :debtId")
    suspend fun deleteByDebt(debtId: Long)

    @Query("SELECT COALESCE(SUM(montoBase), 0) FROM montos_deuda WHERE debtId = :debtId")
    suspend fun sumaMontos(debtId: Long): Double
}
