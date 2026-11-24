package com.marlo.micuentas.notificacion

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.util.Formatos

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("ajustes", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("notificaciones", true)) {
            return Result.success()
        }
        val repo = (applicationContext as MiCuentasApp).repository
        val deudas = repo.getAllDebts()
        val hoy = Formatos.hoy()

        for (deuda in deudas) {
            val totalDeuda = repo.totalDeuda(deuda.id)
            val abonado = repo.totalAbonado(deuda.id)
            val saldo = totalDeuda - abonado
            if (saldo <= 0) continue

            val fechaLimite = deuda.fechaLimite ?: continue
            if (fechaLimite < hoy) {
                Notificaciones.mostrar(
                    applicationContext,
                    "Deuda vencida",
                    "Tenés una deuda vencida de ${Formatos.moneda(saldo)} con ${deuda.nombre}.",
                    idNotificacion = deuda.id.toInt()
                )
            } else {
                val dias = Formatos.diasHasta(fechaLimite)
                if (dias <= 2) {
                    val textoDias = when {
                        dias == 0L -> "vence hoy"
                        dias == 1L -> "vence mañana"
                        else -> "vence en $dias días"
                    }
                    Notificaciones.mostrar(
                        applicationContext,
                        "Deuda por vencer",
                        "La deuda de ${Formatos.moneda(saldo)} con ${deuda.nombre} $textoDias.",
                        idNotificacion = deuda.id.toInt()
                    )
                }
            }
        }
        return Result.success()
    }
}
