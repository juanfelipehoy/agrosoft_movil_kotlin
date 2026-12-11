package com.agrosoft.movil.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.agrosoft.movil.di.Grafo

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val resultado = Grafo.koin.get<SyncManager>().sincronizar()
            if (resultado.exito) Result.success() else Result.retry()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
