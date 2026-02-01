package com.example.pausavisual

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object ProgramadorTareas {

    private const val NOMBRE_UNICO_PERIODICO = "pausa_visual_periodica"
    private const val NOMBRE_UNICO_DEMO = "pausa_visual_demo_rapida"

    /**
     * Modo normal: PeriodicWorkRequest (minimo 15 min).
     */
    fun iniciarPeriodico(contexto: Context, cadaMinutos: Long = 15) {
        val datos = workDataOf("minutos_objetivo" to cadaMinutos.toInt())

        val solicitud = PeriodicWorkRequestBuilder<TrabajadorRecordatorioPausa>(
            cadaMinutos, TimeUnit.MINUTES
        )
            .setInputData(datos)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            )
            .build()

        WorkManager.getInstance(contexto).enqueueUniquePeriodicWork(
            NOMBRE_UNICO_PERIODICO,
            ExistingPeriodicWorkPolicy.UPDATE,
            solicitud
        )
    }

    fun detenerPeriodico(contexto: Context) {
        WorkManager.getInstance(contexto).cancelUniqueWork(NOMBRE_UNICO_PERIODICO)
    }

    /**
     * Modo DEMO: OneTime + reprogramacion (ej. 1 min).
     */
    fun iniciarDemoRapida(contexto: Context, cadaMinutos: Long = 1) {
        programarSiguienteDemo(contexto, cadaMinutos)
    }

    private fun programarSiguienteDemo(contexto: Context, cadaMinutos: Long) {
        val datos = workDataOf("minutos_objetivo" to cadaMinutos.toInt())

        val solicitud = OneTimeWorkRequestBuilder<TrabajadorRecordatorioPausa>()
            .setInputData(datos)
            .setInitialDelay(cadaMinutos, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(contexto).enqueueUniqueWork(
            NOMBRE_UNICO_DEMO,
            ExistingWorkPolicy.REPLACE,
            solicitud
        )

        // Al finalizar, reprograma otra ejecucion.
        WorkManager.getInstance(contexto)
            .getWorkInfoByIdLiveData(solicitud.id)
            .observeForever { info ->
                if (info != null && info.state.isFinished) {
                    programarSiguienteDemo(contexto, cadaMinutos)
                }
            }
    }

    fun detenerDemoRapida(contexto: Context) {
        WorkManager.getInstance(contexto).cancelUniqueWork(NOMBRE_UNICO_DEMO)
    }
}
