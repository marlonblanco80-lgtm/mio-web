package com.marlo.micuentas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.data.Payment
import kotlinx.coroutines.launch

class AddPaymentViewModel(app: Application, savedState: SavedStateHandle) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository
    private val debtId: Long = savedState.get<Long>("debtId") ?: 0L

    fun guardar(
        monto: Double,
        fecha: Long,
        nota: String,
        onGuardado: () -> Unit
    ) {
        viewModelScope.launch {
            repo.addPayment(
                Payment(
                    debtId = debtId,
                    monto = monto,
                    fecha = fecha,
                    nota = nota.trim()
                )
            )
            onGuardado()
        }
    }
}
