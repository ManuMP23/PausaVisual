package com.example.pausavisual

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class TrabajadorRecordatorioPausa(
    contextoApp: Context,
    parametros: WorkerParameters
) : CoroutineWorker(contextoApp, parametros) {

    override suspend fun doWork(): Result {
        val minutosObjetivo = inputData.getInt("minutos_objetivo", 20)

        UtilidadesNotificacion.mostrarNotificacion(
            contexto = applicationContext,
            titulo = "Pausa visual 👀",
            mensaje = "Mira a lo lejos 20s. (Objetivo: cada $minutosObjetivo min)"
        )

        return Result.success()
    }
}
