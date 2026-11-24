package com.marlo.micuentas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.data.Loan
import com.marlo.micuentas.data.LoanAmount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddLoanViewModel(app: Application, savedState: SavedStateHandle) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository
    private val loanId: Long? = savedState.get<Long>("loanId")

    private val _prestamo = MutableStateFlow<Loan?>(null)
    val prestamo: StateFlow<Loan?> = _prestamo

    private val _montos = MutableStateFlow<List<LoanAmount>>(emptyList())
    val montos: StateFlow<List<LoanAmount>> = _montos

    init {
        if (loanId != null) {
            viewModelScope.launch {
                _prestamo.value = repo.getLoan(loanId)
                _montos.value = repo.getMontosLoan(loanId)
            }
        }
    }

    fun guardar(
        nombre: String,
        fechaLimite: Long?,
        tipoInteres: String,
        interesPorcentaje: Double,
        interesMonto: Double,
        cantidadCuotas: Int?,
        montos: List<LoanAmount>,
        onGuardado: () -> Unit
    ) {
        viewModelScope.launch {
            val existente = if (loanId != null) repo.getLoan(loanId) else null
            val prestamo = existente?.copy(
                nombre = nombre.trim(),
                fechaLimite = fechaLimite,
                tipoInteres = tipoInteres,
                interesPorcentaje = interesPorcentaje,
                interesMonto = interesMonto,
                cantidadCuotas = cantidadCuotas
            ) ?: Loan(
                nombre = nombre.trim(),
                fechaLimite = fechaLimite,
                tipoInteres = tipoInteres,
                interesPorcentaje = interesPorcentaje,
                interesMonto = interesMonto,
                cantidadCuotas = cantidadCuotas
            )
            repo.saveLoanWithMontos(prestamo, montos)
            onGuardado()
        }
    }
}
