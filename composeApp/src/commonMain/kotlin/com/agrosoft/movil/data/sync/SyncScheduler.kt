package com.agrosoft.movil.data.sync

expect class SyncScheduler {
    fun programar()
    fun cancelar()
    fun sincronizarAhora()
}
