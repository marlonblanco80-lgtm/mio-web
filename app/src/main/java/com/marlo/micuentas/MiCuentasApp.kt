package com.marlo.micuentas

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.marlo.micuentas.data.Repository
import com.marlo.micuentas.notificacion.Notificaciones
import com.marlo.micuentas.notificacion.ReminderWorker
import java.util.concurrent.TimeUnit

class MiCuentasApp : Application() {

    lateinit var repository: Repository
        private set

    override fun onCreate() {
        super.onCreate()
        AppCheckInitializer.instalar(this)
        repository = Repository(this)
        Notificaciones.crearCanal(this)
        programarRecordatorios()
    }

    private fun programarRecordatorios() {
        val trabajo = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "recordatorios-deudas",
            ExistingPeriodicWorkPolicy.KEEP,
            trabajo
        )
    }
}
