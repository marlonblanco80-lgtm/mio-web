package com.marlo.micuentas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.data.DebtWithTotals
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DebtListUiState(
    val deudas: List<DebtWithTotals> = emptyList(),
    val totalDeuda: Double = 0.0,
    val totalAbonado: Double = 0.0,
    val saldoPendiente: Double = 0.0
)

class DebtListViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository

    val uiState: StateFlow<DebtListUiState> = repo.debtsWithTotals
        .map { lista ->
            DebtListUiState(
                deudas = lista,
                totalDeuda = lista.sumOf { it.totalDeuda },
                totalAbonado = lista.sumOf { it.totalAbonado },
                saldoPendiente = lista.sumOf { it.saldoPendiente }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DebtListUiState())
}
