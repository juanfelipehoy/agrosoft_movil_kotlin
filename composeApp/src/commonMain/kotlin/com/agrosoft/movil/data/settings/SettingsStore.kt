package com.agrosoft.movil.data.settings

import com.agrosoft.movil.core.normalizarUrlServidor
import com.agrosoft.movil.domain.Sesion
import com.agrosoft.movil.domain.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SettingsStore(private val almacen: AlmacenPreferencias) {

    private object Claves {
        const val TOKEN = "token"
        const val USUARIO_ID = "usuario_id"
        const val NOMBRE = "nombre"
        const val APELLIDO = "apellido"
        const val CORREO = "correo"
        const val TELEFONO = "telefono"
        const val ROL = "rol"
        const val AVATAR = "avatar"
        const val BASE_URL = "base_url"
        const val ULTIMA_SYNC = "ultima_sync"
    }

    private val prefs: Flow<Map<String, String>> = almacen.observar()

    val baseUrl: Flow<String> = prefs
        .map { normalizarUrlServidor(it[Claves.BASE_URL] ?: "", SERVIDOR_POR_DEFECTO) }
        .distinctUntilChanged()

    val token: Flow<String?> = prefs
        .map { it[Claves.TOKEN]?.takeIf { valor -> valor.isNotBlank() } }
        .distinctUntilChanged()

    val usuario: Flow<Usuario?> = prefs.map { datos -> datos.aUsuario() }.distinctUntilChanged()

    val sesion: Flow<Sesion?> = prefs.map { datos ->
        val token = datos[Claves.TOKEN]?.takeIf { it.isNotBlank() } ?: return@map null
        val usuario = datos.aUsuario() ?: return@map null
        Sesion(token = token, usuario = usuario)
    }.distinctUntilChanged()

    val ultimaSync: Flow<String?> = prefs
        .map { it[Claves.ULTIMA_SYNC] }
        .distinctUntilChanged()

    suspend fun tokenActual(): String? = token.first()
    suspend fun baseUrlActual(): String = baseUrl.first()

    suspend fun guardarBaseUrl(url: String) {
        almacen.guardar(mapOf(Claves.BASE_URL to normalizarUrlServidor(url, SERVIDOR_POR_DEFECTO)))
    }

    suspend fun guardarSesion(token: String, usuario: Usuario) {
        almacen.guardar(
            mapOf(
                Claves.TOKEN to token,
                Claves.USUARIO_ID to usuario.id.toString(),
                Claves.NOMBRE to usuario.nombre,
                Claves.APELLIDO to usuario.apellido,
                Claves.CORREO to usuario.correo,
                Claves.TELEFONO to usuario.telefono,
                Claves.ROL to usuario.rol,
                Claves.AVATAR to (usuario.avatarUrl ?: "")
            )
        )
    }

    suspend fun guardarUsuario(usuario: Usuario) {
        almacen.guardar(
            mapOf(
                Claves.NOMBRE to usuario.nombre,
                Claves.APELLIDO to usuario.apellido,
                Claves.CORREO to usuario.correo,
                Claves.TELEFONO to usuario.telefono,
                Claves.ROL to usuario.rol,
                Claves.AVATAR to (usuario.avatarUrl ?: "")
            )
        )
    }

    suspend fun marcarSync(momento: String) {
        almacen.guardar(mapOf(Claves.ULTIMA_SYNC to momento))
    }

    suspend fun cerrarSesion() {
        almacen.eliminar(
            setOf(
                Claves.TOKEN,
                Claves.USUARIO_ID,
                Claves.NOMBRE,
                Claves.APELLIDO,
                Claves.CORREO,
                Claves.TELEFONO,
                Claves.ROL,
                Claves.AVATAR
            )
        )
    }

    private fun Map<String, String>.aUsuario(): Usuario? {
        val id = this[Claves.USUARIO_ID]?.toIntOrNull() ?: return null
        return Usuario(
            id = id,
            nombre = this[Claves.NOMBRE] ?: "",
            apellido = this[Claves.APELLIDO] ?: "",
            correo = this[Claves.CORREO] ?: "",
            telefono = this[Claves.TELEFONO] ?: "",
            rol = this[Claves.ROL] ?: "USER",
            avatarUrl = this[Claves.AVATAR]?.takeIf { it.isNotBlank() }
        )
    }

    companion object {
        const val SERVIDOR_POR_DEFECTO = "https://bullhorn-blah-line.ngrok-free.dev"
    }
}
