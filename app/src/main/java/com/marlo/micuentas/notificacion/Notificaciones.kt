package com.marlo.micuentas.notificacion

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.getSystemService

object Notificaciones {

    private const val CANAL_ID = "recordatorios"

    fun crearCanal(context: Context) {
        val canal = NotificationChannel(
            CANAL_ID,
            "Recordatorios de deudas",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Te avisa cuando una deuda está próxima a vencer o vencida"
        }
        context.getSystemService<NotificationManager>()?.createNotificationChannel(canal)
    }

    fun mostrar(context: Context, titulo: String, mensaje: String, idNotificacion: Int = 1) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(idNotificacion, notificacion)
    }
}
