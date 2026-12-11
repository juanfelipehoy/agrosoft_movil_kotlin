package com.agrosoft.movil.di

import com.agrosoft.movil.data.api.AgroApi
import com.agrosoft.movil.data.local.DriverFactory
import com.agrosoft.movil.data.photos.PhotoStore
import com.agrosoft.movil.data.repository.ActividadRepository
import com.agrosoft.movil.data.repository.AuthRepository
import com.agrosoft.movil.data.repository.CultivoRepository
import com.agrosoft.movil.data.settings.SettingsStore
import com.agrosoft.movil.data.sync.SyncManager
import com.agrosoft.movil.db.AgroSoftDB
import org.koin.core.Koin
import org.koin.dsl.module

val moduloComun = module {
    single { SettingsStore(get()) }
    single { AgroApi(get()) }
    single { AgroSoftDB(get<DriverFactory>().crearDriver()) }
    single { AuthRepository(get(), get()) }
    single { CultivoRepository(get(), get(), get()) }
    single { SyncManager(db = get(), api = get(), settings = get(), fotos = get<PhotoStore>()) }
    single { ActividadRepository(db = get(), fotos = get(), settings = get(), sync = get()) }
}

expect val moduloPlataforma: org.koin.core.module.Module

/** Referencia global creada por la aplicación Android o iOS al iniciar. */
object Grafo {
    lateinit var koin: Koin
    var iniciado: Boolean = false

    fun <T : Any> obtener(clase: kotlin.reflect.KClass<T>): T = koin.get(clase)
}
