package com.agrosoft.movil

import androidx.compose.ui.window.ComposeUIViewController
import com.agrosoft.movil.data.sync.SyncScheduler
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.di.moduloComun
import com.agrosoft.movil.di.moduloPlataforma
import com.agrosoft.movil.ui.App
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    iniciarKoinIos()
    return ComposeUIViewController { App() }
}

private fun iniciarKoinIos() {
    if (Grafo.iniciado) return
    Grafo.koin = startKoin {
        modules(moduloComun, moduloPlataforma)
    }.koin
    Grafo.iniciado = true
    Grafo.koin.get<SyncScheduler>().programar()
}
