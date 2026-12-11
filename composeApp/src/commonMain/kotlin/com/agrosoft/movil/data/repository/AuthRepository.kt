package com.agrosoft.movil.data.repository

import com.agrosoft.movil.data.api.AgroApi
import com.agrosoft.movil.data.local.aDominio
import com.agrosoft.movil.data.settings.SettingsStore
import com.agrosoft.movil.domain.Sesion
import com.agrosoft.movil.domain.Usuario
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: AgroApi,
    private val settings: SettingsStore
) {
    val sesion: Flow<Sesion?> = settings.sesion
    val usuario: Flow<Usuario?> = settings.usuario
    val baseUrl: Flow<String> = settings.baseUrl
    val ultimaSync: Flow<String?> = settings.ultimaSync

    suspend fun iniciarSesion(correo: String, password: String): Usuario {
        val respuesta = api.login(correo, password)
        val usuario = respuesta.usuario.aDominio()
        settings.guardarSesion(respuesta.token, usuario)
        return usuario
    }

    suspend fun registrar(
        nombre: String,
        apellido: String,
        correo: String,
        password: String,
        telefono: String
    ): Usuario {
        val respuesta = api.registro(nombre, apellido, correo, password, telefono)
        val usuario = respuesta.usuario.aDominio()
        settings.guardarSesion(respuesta.token, usuario)
        return usuario
    }

    suspend fun actualizarPerfil(nombre: String, apellido: String, telefono: String): Usuario {
        val usuario = api.actualizarPerfil(nombre, apellido, telefono).aDominio()
        settings.guardarUsuario(usuario)
        return usuario
    }

    suspend fun refrescarPerfil(): Usuario? {
        return runCatching {
            val usuario = api.perfil().aDominio()
            settings.guardarUsuario(usuario)
            usuario
        }.getOrNull()
    }

    suspend fun recuperarPassword(correo: String): String =
        api.recuperarPassword(correo).mensaje

    suspend fun correoExiste(correo: String, telefono: String? = null) =
        api.correoExiste(correo, telefono)

    suspend fun restablecerDirecto(correo: String, telefono: String, password: String): Usuario {
        val respuesta = api.restablecerDirecto(correo, telefono, password)
        val usuario = respuesta.usuario.aDominio()
        settings.guardarSesion(respuesta.token, usuario)
        return usuario
    }

    suspend fun guardarServidor(url: String) = settings.guardarBaseUrl(url)

    suspend fun probarServidor(url: String? = null): Boolean = api.salud(url)

    suspend fun cerrarSesion() = settings.cerrarSesion()
}
