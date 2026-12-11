package com.agrosoft.movil.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

actual class SyncScheduler(private val context: Context) {

    actual fun programar() {
        val restricciones = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val trabajo = PeriodicWorkRequestBuilder<SyncWorker>(30, TimeUnit.MINUTES)
            .setConstraints(restricciones)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "agrosoft-sincronizacion",
            ExistingPeriodicWorkPolicy.UPDATE,
            trabajo
        )
    }

    actual fun sincronizarAhora() {
        val trabajo = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "agrosoft-sincronizacion-ahora",
            ExistingWorkPolicy.REPLACE,
            trabajo
        )
    }

    actual fun cancelar() {
        WorkManager.getInstance(context).cancelUniqueWork("agrosoft-sincronizacion")
        WorkManager.getInstance(context).cancelUniqueWork("agrosoft-sincronizacion-ahora")
    }
}
