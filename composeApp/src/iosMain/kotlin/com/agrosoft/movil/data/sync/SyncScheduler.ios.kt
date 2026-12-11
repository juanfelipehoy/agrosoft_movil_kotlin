package com.agrosoft.movil.data.sync

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

actual class SyncScheduler(
    private val syncManager: SyncManager
) {
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var trabajo: Job? = null

    actual fun programar() {
        if (trabajo != null) return
        trabajo = alcance.launch {
            while (isActive) {
                delay(60_000)
                runCatching { syncManager.sincronizar() }
            }
        }
    }

    actual fun sincronizarAhora() {
        alcance.launch {
            runCatching { syncManager.sincronizar() }
        }
    }

    actual fun cancelar() {
        trabajo?.cancel()
        trabajo = null
    }
}
