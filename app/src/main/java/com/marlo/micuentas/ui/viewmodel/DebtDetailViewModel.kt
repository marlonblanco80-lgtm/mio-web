package com.marlo.micuentas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.data.Debt
import com.marlo.micuentas.data.MontoDeuda
import com.marlo.micuentas.data.Payment
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DebtDetailUiState(
    val deuda: Debt? = null,
    val montos: List<MontoDeuda> = emptyList(),
    val abonos: List<Payment> = emptyList(),
    val totalDeuda: Double = 0.0,
    val totalAbonado: Double = 0.0,
    val cargando: Boolean = true
) {
    val saldoPendiente: Double get() = totalDeuda - totalAbonado

    val progreso: Float
        get() = if (totalDeuda > 0) {
            (totalAbonado / totalDeuda).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
}

class DebtDetailViewModel(app: Application, savedState: SavedStateHandle) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository
    private val debtId: Long = savedState.get<Long>("debtId") ?: 0L

    val uiState: StateFlow<DebtDetailUiState> =
        combine(
            repo.debtById(debtId),
            repo.montosByDebt(debtId),
            repo.paymentsByDebt(debtId)
        ) { deuda, montos, abonos ->
            DebtDetailUiState(
                deuda = deuda,
                montos = montos,
                abonos = abonos,
                totalDeuda = if (deuda != null) {
                    deuda.totalConInteres(montos.sumOf { it.montoBase })
                } else {
                    0.0
                },
                totalAbonado = abonos.sumOf { it.monto },
                cargando = deuda == null
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DebtDetailUiState())

    fun eliminarAbono(abono: Payment) {
        viewModelScope.launch { repo.deletePayment(abono) }
    }

    fun eliminarDeuda() {
        viewModelScope.launch {
            repo.getDebt(debtId)?.let { repo.deleteDebt(it) }
        }
    }
}
