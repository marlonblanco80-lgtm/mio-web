package com.marlo.micuentas.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {

    companion object {
        private const val QUERY_CON_TOTALS = """
            SELECT deudas.*,
                   (SELECT COALESCE(SUM(m.montoBase), 0)
                    FROM montos_deuda m WHERE m.debtId = deudas.id) AS sumaMontos,
                   (SELECT COUNT(*) FROM montos_deuda m WHERE m.debtId = deudas.id) AS cantidadMontos,
                   (SELECT COALESCE(SUM(a.monto), 0) FROM abonos a WHERE a.debtId = deudas.id) AS totalAbonado,
                   (SELECT COUNT(*) FROM abonos a WHERE a.debtId = deudas.id) AS cantidadAbonos
            FROM deudas
            WHERE deudas.fechaFinalizacion IS NULL
            ORDER BY deudas.fechaCreacion DESC
        """

        private const val QUERY_HISTORIAL = """
            SELECT deudas.*,
                   (SELECT COALESCE(SUM(m.montoBase), 0)
                    FROM montos_deuda m WHERE m.debtId = deudas.id) AS sumaMontos,
                   (SELECT COUNT(*) FROM montos_deuda m WHERE m.debtId = deudas.id) AS cantidadMontos,
                   (SELECT COALESCE(SUM(a.monto), 0) FROM abonos a WHERE a.debtId = deudas.id) AS totalAbonado,
                   (SELECT COUNT(*) FROM abonos a WHERE a.debtId = deudas.id) AS cantidadAbonos
            FROM deudas
            WHERE deudas.fechaFinalizacion IS NOT NULL
            ORDER BY deudas.fechaFinalizacion DESC
        """
    }

    @Insert
    suspend fun insert(debt: Debt): Long

    @Update
    suspend fun update(debt: Debt)

    @Delete
    suspend fun delete(debt: Debt)

    @Query("SELECT * FROM deudas WHERE id = :id")
    fun observeById(id: Long): Flow<Debt?>

    @Query("SELECT * FROM deudas WHERE id = :id")
    suspend fun getById(id: Long): Debt?

    @Query("SELECT * FROM deudas")
    suspend fun getAll(): List<Debt>

    @Transaction
    @Query(QUERY_CON_TOTALS)
    fun observeWithTotals(): Flow<List<DebtWithTotals>>

    @Transaction
    @Query(QUERY_HISTORIAL)
    fun observeHistorial(): Flow<List<DebtWithTotals>>

    @Query("UPDATE deudas SET fechaFinalizacion = :fecha WHERE id = :id")
    suspend fun marcarFinalizada(id: Long, fecha: Long)

    @Query("UPDATE deudas SET fechaFinalizacion = NULL WHERE id = :id")
    suspend fun reabrir(id: Long)
}
