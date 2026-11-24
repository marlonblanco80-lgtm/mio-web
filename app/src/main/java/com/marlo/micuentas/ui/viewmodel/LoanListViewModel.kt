package com.marlo.micuentas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.data.LoanWithTotals
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LoanListUiState(
    val prestamos: List<LoanWithTotals> = emptyList(),
    val totalPrestamo: Double = 0.0,
    val totalCobrado: Double = 0.0,
    val saldoPendiente: Double = 0.0
)

class LoanListViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository

    val uiState: StateFlow<LoanListUiState> = repo.loansWithTotals
        .map { lista ->
            LoanListUiState(
                prestamos = lista,
                totalPrestamo = lista.sumOf { it.totalPrestamo },
                totalCobrado = lista.sumOf { it.totalCobrado },
                saldoPendiente = lista.sumOf { it.saldoPendiente }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoanListUiState())
}
