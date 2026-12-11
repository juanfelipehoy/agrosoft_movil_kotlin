package com.agrosoft.movil.di

import com.agrosoft.movil.data.local.DriverFactory
import com.agrosoft.movil.data.photos.PhotoStore
import com.agrosoft.movil.data.settings.AlmacenPreferencias
import com.agrosoft.movil.data.settings.AlmacenPreferenciasIOS
import com.agrosoft.movil.data.sync.SyncScheduler
import org.koin.core.module.Module
import org.koin.dsl.module

actual val moduloPlataforma: Module = module {
    single<AlmacenPreferencias> { AlmacenPreferenciasIOS() }
    single { DriverFactory() }
    single { PhotoStore() }
    single { SyncScheduler(get()) }
}
