package com.marlo.micuentas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.data.Loan
import com.marlo.micuentas.data.LoanAmount
import com.marlo.micuentas.data.LoanPayment
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LoanDetailUiState(
    val prestamo: Loan? = null,
    val montos: List<LoanAmount> = emptyList(),
    val cobros: List<LoanPayment> = emptyList(),
    val totalPrestamo: Double = 0.0,
    val totalCobrado: Double = 0.0,
    val cargando: Boolean = true
) {
    val saldoPendiente: Double get() = totalPrestamo - totalCobrado

    val progreso: Float
        get() = if (totalPrestamo > 0) {
            (totalCobrado / totalPrestamo).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
}

class LoanDetailViewModel(app: Application, savedState: SavedStateHandle) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository
    private val loanId: Long = savedState.get<Long>("loanId") ?: 0L

    val uiState: StateFlow<LoanDetailUiState> =
        combine(
            repo.loanById(loanId),
            repo.montosByLoan(loanId),
            repo.paymentsByLoan(loanId)
        ) { prestamo, montos, cobros ->
            LoanDetailUiState(
                prestamo = prestamo,
                montos = montos,
                cobros = cobros,
                totalPrestamo = if (prestamo != null) {
                    prestamo.totalConInteres(montos.sumOf { it.montoBase })
                } else {
                    0.0
                },
                totalCobrado = cobros.sumOf { it.monto },
                cargando = prestamo == null
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoanDetailUiState())

    fun eliminarCobro(cobro: LoanPayment) {
        viewModelScope.launch { repo.deleteLoanPayment(cobro) }
    }

    fun eliminarPrestamo() {
        viewModelScope.launch {
            repo.getLoan(loanId)?.let { repo.deleteLoan(it) }
        }
    }
}
