package com.marlo.micuentas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.data.LoanPayment
import kotlinx.coroutines.launch

class AddLoanPaymentViewModel(app: Application, savedState: SavedStateHandle) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository
    private val loanId: Long = savedState.get<Long>("loanId") ?: 0L

    fun guardar(
        monto: Double,
        fecha: Long,
        nota: String,
        onGuardado: () -> Unit
    ) {
        viewModelScope.launch {
            repo.addLoanPayment(
                LoanPayment(
                    loanId = loanId,
                    monto = monto,
                    fecha = fecha,
                    nota = nota.trim()
                )
            )
            onGuardado()
        }
    }
}
