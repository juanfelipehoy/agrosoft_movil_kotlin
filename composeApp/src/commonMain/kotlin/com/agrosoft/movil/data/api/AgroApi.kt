package com.agrosoft.movil.data.api

import com.agrosoft.movil.core.normalizarUrlServidor
import com.agrosoft.movil.data.settings.SettingsStore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ApiError(mensaje: String, val codigo: Int = 0) : Exception(mensaje)

fun Throwable.mensajeUsuario(): String {
    return when (this) {
        is ApiError -> message ?: "Ocurrio un error."
        else -> {
            val texto = message?.lowercase() ?: ""
            when {
                "timeout" in texto || "timed out" in texto ->
                    "La conexion tardo demasiado. Revisa tu internet e intenta de nuevo."
                "unable to resolve host" in texto || "failed to connect" in texto ||
                    "connection refused" in texto || "network" in texto ||
                    "unable to connect" in texto ->
                    "No pudimos conectar con el servidor. Revisa tu internet o la direccion del servidor."
                else -> "No pudimos conectar con el servidor. Revisa tu internet e intenta de nuevo."
            }
        }
    }
}

class AgroApi(private val settings: SettingsStore) {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        isLenient = true
    }

    private val client = HttpClient {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            requestTimeoutMillis = 25_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 25_000
        }
        expectSuccess = false
    }

    private suspend fun base(): String = settings.baseUrlActual().trimEnd('/')

    private suspend fun authHeader(): String =
        settings.tokenActual() ?: throw ApiError("Debes iniciar sesion.")

    private suspend fun verificarRespuesta(respuesta: HttpResponse) {
        if (respuesta.status.value in 200..299) return
        val texto = runCatching { respuesta.bodyAsText() }.getOrElse { "" }
        val mensaje = runCatching {
            json.decodeFromString<ErrorDto>(texto).error
        }.getOrElse { "" }
        val textoMinusculas = texto.lowercase()
        val esErrorTunel = "<html" in textoMinusculas && "ngrok" in textoMinusculas
        val rutaNoEncontrada = respuesta.status.value == 404 &&
            mensaje.contains("ruta no encontrada", ignoreCase = true)
        val legible = when {
            mensaje.isNotBlank() && !rutaNoEncontrada -> mensaje
            esErrorTunel ->
                "El servidor publico esta apagado. Abre el iniciador de AgroSoft en el PC o configura la direccion local."
            rutaNoEncontrada ->
                "El servidor no tiene esa funcion. Reinicia AgroSoftServidor para cargar la version actual."
            else -> when (respuesta.status.value) {
                401 -> "Tu sesion vencio. Vuelve a iniciar sesion."
                403 -> "No tienes permiso para realizar esta accion."
                404 -> "No encontramos la informacion solicitada."
                502, 503, 504 ->
                    "El servidor publico no esta disponible. Revisa que la API y el tunel esten encendidos."
                else -> "El servidor no pudo completar la operacion (${respuesta.status.value})."
            }
        }
        throw ApiError(legible, respuesta.status.value)
    }

    private suspend inline fun <reified T> procesar(respuesta: HttpResponse): T {
        verificarRespuesta(respuesta)
        return respuesta.body()
    }

    suspend fun login(correo: String, password: String): AuthResponse {
        val respuesta = client.post("${base()}/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(correo.trim(), password))
        }
        return procesar(respuesta)
    }

    suspend fun registro(
        nombre: String,
        apellido: String,
        correo: String,
        password: String,
        telefono: String
    ): AuthResponse {
        val respuesta = client.post("${base()}/api/auth/registro") {
            contentType(ContentType.Application.Json)
            setBody(
                RegistroRequest(
                    nombre.trim(),
                    apellido.trim(),
                    correo.trim().lowercase(),
                    password,
                    telefono.trim()
                )
            )
        }
        return procesar(respuesta)
    }

    suspend fun recuperarPassword(correo: String): MensajeDto {
        val respuesta = client.post("${base()}/api/auth/recuperar") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("correo" to correo.trim().lowercase()))
        }
        return procesar(respuesta)
    }

    suspend fun correoExiste(correo: String, telefono: String? = null): CorreoExisteDto {
        val cuerpo = buildMap {
            put("correo", correo.trim().lowercase())
            if (!telefono.isNullOrBlank()) put("telefono", telefono.trim())
        }
        val respuesta = client.post("${base()}/api/auth/correo-existe") {
            contentType(ContentType.Application.Json)
            setBody(cuerpo)
        }
        return procesar(respuesta)
    }

    suspend fun restablecerDirecto(correo: String, telefono: String, password: String): AuthResponse {
        val respuesta = client.post("${base()}/api/auth/restablecer-directo") {
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "correo" to correo.trim().lowercase(),
                    "telefono" to telefono.trim(),
                    "password" to password
                )
            )
        }
        return procesar(respuesta)
    }

    suspend fun perfil(): UsuarioDto {
        val respuesta = client.get("${base()}/api/auth/me") {
            bearerAuth(authHeader())
        }
        return procesar(respuesta)
    }

    suspend fun actualizarPerfil(nombre: String, apellido: String, telefono: String): UsuarioDto {
        val respuesta = client.patch("${base()}/api/auth/me") {
            bearerAuth(authHeader())
            contentType(ContentType.Application.Json)
            setBody(ActualizarPerfilRequest(nombre.trim(), apellido.trim(), telefono.trim()))
        }
        return procesar(respuesta)
    }

    suspend fun cultivos(): List<CultivoDto> {
        val respuesta = client.get("${base()}/api/cultivos") {
            bearerAuth(authHeader())
        }
        return procesar(respuesta)
    }

    suspend fun crearCultivo(datos: CrearCultivoRequest): CultivoDto {
        val respuesta = client.post("${base()}/api/cultivos") {
            bearerAuth(authHeader())
            contentType(ContentType.Application.Json)
            setBody(datos)
        }
        return procesar(respuesta)
    }

    suspend fun actualizarCultivo(id: Int, datos: CrearCultivoRequest): CultivoDto {
        val respuesta = client.patch("${base()}/api/cultivos/$id") {
            bearerAuth(authHeader())
            contentType(ContentType.Application.Json)
            setBody(datos)
        }
        return procesar(respuesta)
    }

    suspend fun eliminarCultivo(id: Int) {
        verificarRespuesta(
            client.delete("${base()}/api/cultivos/$id") {
                bearerAuth(authHeader())
            }
        )
    }

    suspend fun subirFotoCultivo(cultivoId: Int, bytes: ByteArray): CultivoDto {
        val respuesta = client.submitFormWithBinaryData(
            url = "${base()}/api/cultivos/$cultivoId/foto",
            formData = formData {
                append("archivo", bytes, fotoHeaders())
            }
        ) {
            bearerAuth(authHeader())
        }
        return procesar(respuesta)
    }

    suspend fun actividades(): List<ActividadDto> {
        val respuesta = client.get("${base()}/api/actividades?limit=300") {
            bearerAuth(authHeader())
        }
        return procesar(respuesta)
    }

    suspend fun crearActividad(datos: CrearActividadRequest): ActividadDto {
        val respuesta = client.post("${base()}/api/actividades") {
            bearerAuth(authHeader())
            contentType(ContentType.Application.Json)
            setBody(datos)
        }
        return procesar(respuesta)
    }

    suspend fun eliminarActividad(id: Int) {
        verificarRespuesta(
            client.delete("${base()}/api/actividades/$id") {
                bearerAuth(authHeader())
            }
        )
    }

    suspend fun subirEvidencia(
        actividadId: Int,
        clientUuid: String,
        descripcion: String,
        bytes: ByteArray
    ): EvidenciaDto {
        val respuesta = client.submitFormWithBinaryData(
            url = "${base()}/api/actividades/$actividadId/evidencias",
            formData = formData {
                append("archivo", bytes, fotoHeaders())
                append("clientUuid", clientUuid)
                append("descripcion", descripcion)
            }
        ) {
            bearerAuth(authHeader())
        }
        return procesar(respuesta)
    }

    suspend fun resumen(): ResumenDto {
        val respuesta = client.get("${base()}/api/resumen") {
            bearerAuth(authHeader())
        }
        return procesar(respuesta)
    }

    suspend fun salud(baseUrl: String? = null): Boolean {
        val raiz = baseUrl
            ?.let { normalizarUrlServidor(it, SettingsStore.SERVIDOR_POR_DEFECTO) }
            ?: base()
        return try {
            val respuesta = client.get("$raiz/api/salud")
            respuesta.status.value in 200..299
        } catch (_: Exception) {
            false
        }
    }

    fun cerrar() {
        client.close()
    }

    private fun fotoHeaders() = Headers.build {
        append(HttpHeaders.ContentType, "image/jpeg")
        append(HttpHeaders.ContentDisposition, "filename=\"evidencia.jpg\"")
    }
}
