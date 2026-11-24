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

data class HistorialUiState(
    val deudas: List<DebtWithTotals> = emptyList()
)

class HistorialViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository

    val uiState: StateFlow<HistorialUiState> = repo.historial
        .map { HistorialUiState(deudas = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistorialUiState())
}
