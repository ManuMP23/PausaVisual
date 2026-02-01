package com.example.pausavisual

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlin.random.Random

object UtilidadesNotificacion {

    private const val ID_CANAL = "recordatorios_pausa"

    fun asegurarCanal(contexto: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                ID_CANAL,
                "Recordatorios de Pausa Visual",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones para recordar pausas visuales"
            }

            val gestor = contexto.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            gestor.createNotificationChannel(canal)
        }
    }

    fun mostrarNotificacion(contexto: Context, titulo: String, mensaje: String) {
        asegurarCanal(contexto)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permiso = ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permiso != PackageManager.PERMISSION_GRANTED) {
                Log.e("PausaVisual", "Sin permiso POST_NOTIFICATIONS. No se puede mostrar la notificacion.")
                return
            }
        }

        val notificacion = NotificationCompat.Builder(contexto, ID_CANAL)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        Log.d("PausaVisual", "Enviando notificacion...")
        NotificationManagerCompat.from(contexto).notify(Random.nextInt(), notificacion)
    }
}
