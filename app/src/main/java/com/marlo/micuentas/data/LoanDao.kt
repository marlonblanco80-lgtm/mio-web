package com.marlo.micuentas.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {

    @Insert
    suspend fun insert(loan: Loan): Long

    @Update
    suspend fun update(loan: Loan)

    @Delete
    suspend fun delete(loan: Loan)

    @Query("SELECT * FROM prestamos WHERE id = :id")
    fun observeById(id: Long): Flow<Loan?>

    @Query("SELECT * FROM prestamos WHERE id = :id")
    suspend fun getById(id: Long): Loan?

    @Query("SELECT * FROM prestamos")
    suspend fun getAll(): List<Loan>

    @Transaction
    @Query(
        """
        SELECT prestamos.*,
               (SELECT COALESCE(SUM(m.montoBase), 0)
                FROM montos_prestamo m WHERE m.loanId = prestamos.id) AS sumaMontos,
               (SELECT COUNT(*) FROM montos_prestamo m WHERE m.loanId = prestamos.id) AS cantidadMontos,
               (SELECT COALESCE(SUM(c.monto), 0) FROM cobros c WHERE c.loanId = prestamos.id) AS totalCobrado,
               (SELECT COUNT(*) FROM cobros c WHERE c.loanId = prestamos.id) AS cantidadCobros
        FROM prestamos
        WHERE prestamos.fechaFinalizacion IS NULL
        ORDER BY prestamos.fechaCreacion DESC
        """
    )
    fun observeWithTotals(): Flow<List<LoanWithTotals>>

    @Transaction
    @Query(
        """
        SELECT prestamos.*,
               (SELECT COALESCE(SUM(m.montoBase), 0)
                FROM montos_prestamo m WHERE m.loanId = prestamos.id) AS sumaMontos,
               (SELECT COUNT(*) FROM montos_prestamo m WHERE m.loanId = prestamos.id) AS cantidadMontos,
               (SELECT COALESCE(SUM(c.monto), 0) FROM cobros c WHERE c.loanId = prestamos.id) AS totalCobrado,
               (SELECT COUNT(*) FROM cobros c WHERE c.loanId = prestamos.id) AS cantidadCobros
        FROM prestamos
        WHERE prestamos.fechaFinalizacion IS NOT NULL
        ORDER BY prestamos.fechaFinalizacion DESC
        """
    )
    fun observeHistorial(): Flow<List<LoanWithTotals>>

    @Query("UPDATE prestamos SET fechaFinalizacion = :fecha WHERE id = :id")
    suspend fun marcarFinalizada(id: Long, fecha: Long)

    @Query("UPDATE prestamos SET fechaFinalizacion = NULL WHERE id = :id")
    suspend fun reabrir(id: Long)
}
