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

data class HistorialPrestamosUiState(
    val prestamos: List<LoanWithTotals> = emptyList()
)

class HistorialPrestamosViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository

    val uiState: StateFlow<HistorialPrestamosUiState> = repo.historialPrestamos
        .map { HistorialPrestamosUiState(prestamos = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistorialPrestamosUiState())
}
