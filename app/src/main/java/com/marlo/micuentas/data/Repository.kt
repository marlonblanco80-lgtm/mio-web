package com.marlo.micuentas.data

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class Repository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val debtDao = db.debtDao()
    private val montoDao = db.montoDao()
    private val paymentDao = db.paymentDao()
    private val loanDao = db.loanDao()
    private val loanAmountDao = db.loanAmountDao()
    private val loanPaymentDao = db.loanPaymentDao()

    val cloudSync = CloudSyncManager(context.applicationContext, db)

    val debtsWithTotals: Flow<List<DebtWithTotals>> = debtDao.observeWithTotals()

    val historial: Flow<List<DebtWithTotals>> = debtDao.observeHistorial()

    fun debtById(id: Long): Flow<Debt?> = debtDao.observeById(id)

    fun montosByDebt(debtId: Long): Flow<List<MontoDeuda>> = montoDao.observeByDebt(debtId)

    fun paymentsByDebt(debtId: Long): Flow<List<Payment>> = paymentDao.observeByDebt(debtId)

    suspend fun saveDebtWithMontos(debt: Debt, montos: List<MontoDeuda>) {
        val savedId = db.withTransaction {
            val id = if (debt.id == 0L) {
                debtDao.insert(debt)
            } else {
                debtDao.update(debt)
                debt.id
            }
            montoDao.deleteByDebt(id)
            montoDao.insertAll(montos.map { it.copy(debtId = id) })
            id
        }
        cloudSync.pushDebt(savedId)
    }

    suspend fun deleteDebt(debt: Debt) {
        debtDao.delete(debt)
        cloudSync.deleteDebt(debt.id)
    }

    suspend fun getDebt(id: Long): Debt? = debtDao.getById(id)

    suspend fun getMontos(debtId: Long): List<MontoDeuda> = montoDao.getByDebt(debtId)

    suspend fun totalDeuda(debtId: Long): Double {
        val deuda = debtDao.getById(debtId) ?: return 0.0
        val suma = montoDao.sumaMontos(debtId)
        return deuda.totalConInteres(suma)
    }

    suspend fun addPayment(payment: Payment) {
        paymentDao.insert(payment)
        actualizarEstado(payment.debtId)
        cloudSync.pushDebt(payment.debtId)
    }

    suspend fun deletePayment(payment: Payment) {
        paymentDao.delete(payment)
        actualizarEstado(payment.debtId)
        cloudSync.pushDebt(payment.debtId)
    }

    private suspend fun actualizarEstado(debtId: Long) {
        val deuda = debtDao.getById(debtId) ?: return
        val suma = montoDao.sumaMontos(debtId)
        val saldo = deuda.totalConInteres(suma) - paymentDao.totalAbonado(debtId)
        val finalizada = deuda.fechaFinalizacion != null
        when {
            saldo <= 0 && !finalizada ->
                debtDao.marcarFinalizada(debtId, System.currentTimeMillis())

            saldo > 0 && finalizada -> debtDao.reabrir(debtId)
        }
    }

    suspend fun totalAbonado(debtId: Long): Double = paymentDao.totalAbonado(debtId)

    suspend fun getAllDebts(): List<Debt> = debtDao.getAll()

    // --- Préstamos ---

    val loansWithTotals: Flow<List<LoanWithTotals>> = loanDao.observeWithTotals()

    val historialPrestamos: Flow<List<LoanWithTotals>> = loanDao.observeHistorial()

    fun loanById(id: Long): Flow<Loan?> = loanDao.observeById(id)

    fun montosByLoan(loanId: Long): Flow<List<LoanAmount>> = loanAmountDao.observeByLoan(loanId)

    fun paymentsByLoan(loanId: Long): Flow<List<LoanPayment>> = loanPaymentDao.observeByLoan(loanId)

    suspend fun saveLoanWithMontos(loan: Loan, montos: List<LoanAmount>) {
        val savedId = db.withTransaction {
            val id = if (loan.id == 0L) {
                loanDao.insert(loan)
            } else {
                loanDao.update(loan)
                loan.id
            }
            loanAmountDao.deleteByLoan(id)
            loanAmountDao.insertAll(montos.map { it.copy(loanId = id) })
            id
        }
        cloudSync.pushLoan(savedId)
    }

    suspend fun deleteLoan(loan: Loan) {
        loanDao.delete(loan)
        cloudSync.deleteLoan(loan.id)
    }

    suspend fun getLoan(id: Long): Loan? = loanDao.getById(id)

    suspend fun getMontosLoan(loanId: Long): List<LoanAmount> = loanAmountDao.getByLoan(loanId)

    suspend fun addLoanPayment(payment: LoanPayment) {
        loanPaymentDao.insert(payment)
        actualizarEstadoLoan(payment.loanId)
        cloudSync.pushLoan(payment.loanId)
    }

    suspend fun deleteLoanPayment(payment: LoanPayment) {
        loanPaymentDao.delete(payment)
        actualizarEstadoLoan(payment.loanId)
        cloudSync.pushLoan(payment.loanId)
    }

    private suspend fun actualizarEstadoLoan(loanId: Long) {
        val prestamo = loanDao.getById(loanId) ?: return
        val suma = loanAmountDao.sumaMontos(loanId)
        val saldo = prestamo.totalConInteres(suma) - loanPaymentDao.totalCobrado(loanId)
        val finalizada = prestamo.fechaFinalizacion != null
        when {
            saldo <= 0 && !finalizada ->
                loanDao.marcarFinalizada(loanId, System.currentTimeMillis())

            saldo > 0 && finalizada -> loanDao.reabrir(loanId)
        }
    }

    suspend fun totalCobrado(loanId: Long): Double = loanPaymentDao.totalCobrado(loanId)

    suspend fun getAllLoans(): List<Loan> = loanDao.getAll()
}
