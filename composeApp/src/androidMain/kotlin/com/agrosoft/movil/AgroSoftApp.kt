package com.agrosoft.movil

import android.app.Application
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.di.moduloComun
import com.agrosoft.movil.di.moduloPlataforma
import com.agrosoft.movil.data.sync.SyncScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level
import org.koin.core.context.startKoin

class AgroSoftApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Grafo.koin = startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@AgroSoftApp)
            modules(moduloComun, moduloPlataforma)
        }.koin
        Grafo.iniciado = true
        Grafo.koin.get<SyncScheduler>().programar()
    }
}
