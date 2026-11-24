package com.marlo.micuentas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.data.Debt
import com.marlo.micuentas.data.MontoDeuda
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddDebtViewModel(app: Application, savedState: SavedStateHandle) : AndroidViewModel(app) {

    private val repo = (app as MiCuentasApp).repository
    private val debtId: Long? = savedState.get<Long>("debtId")

    private val _deuda = MutableStateFlow<Debt?>(null)
    val deuda: StateFlow<Debt?> = _deuda

    private val _montos = MutableStateFlow<List<MontoDeuda>>(emptyList())
    val montos: StateFlow<List<MontoDeuda>> = _montos

    init {
        if (debtId != null) {
            viewModelScope.launch {
                _deuda.value = repo.getDebt(debtId)
                _montos.value = repo.getMontos(debtId)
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
        montos: List<MontoDeuda>,
        onGuardado: () -> Unit
    ) {
        viewModelScope.launch {
            val existente = if (debtId != null) repo.getDebt(debtId) else null
            val deuda = existente?.copy(
                nombre = nombre.trim(),
                fechaLimite = fechaLimite,
                tipoInteres = tipoInteres,
                interesPorcentaje = interesPorcentaje,
                interesMonto = interesMonto,
                cantidadCuotas = cantidadCuotas
            ) ?: Debt(
                nombre = nombre.trim(),
                fechaLimite = fechaLimite,
                tipoInteres = tipoInteres,
                interesPorcentaje = interesPorcentaje,
                interesMonto = interesMonto,
                cantidadCuotas = cantidadCuotas
            )
            repo.saveDebtWithMontos(deuda, montos)
            onGuardado()
        }
    }
}
