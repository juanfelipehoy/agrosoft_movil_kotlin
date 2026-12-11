package com.agrosoft.movil.data.local

import com.agrosoft.movil.data.api.ActividadDto
import com.agrosoft.movil.data.api.CultivoDto
import com.agrosoft.movil.data.api.UsuarioDto
import com.agrosoft.movil.domain.Actividad
import com.agrosoft.movil.domain.Cultivo
import com.agrosoft.movil.domain.Evidencia
import com.agrosoft.movil.domain.Usuario
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

val jsonApp = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = true
}

@Serializable
data class EvidenciaCache(
    val url: String? = null,
    val descripcion: String = "",
    val local: Boolean = false
)

fun UsuarioDto.aDominio(): Usuario = Usuario(
    id = id,
    nombre = nombre,
    apellido = apellido,
    correo = correo,
    telefono = telefono,
    rol = rol,
    avatarUrl = avatarUrl
)

fun CultivoDto.aDominio(): Cultivo = Cultivo(
    clientUuid = clientUuid,
    serverId = id,
    nombre = nombre,
    variedad = variedad,
    area = areaHectareas,
    unidad = unidad,
    fotoUrl = fotoUrl,
    fechaSiembra = fechaSiembra,
    estado = estado,
    notas = notas,
    totalActividades = totalActividades,
    creadoEn = creadoEn,
    syncEstado = "synced"
)

fun com.agrosoft.movil.db.Cultivo.aDominio(): Cultivo = Cultivo(
    clientUuid = client_uuid,
    serverId = server_id?.toInt(),
    nombre = nombre,
    variedad = variedad,
    area = area.toDouble(),
    unidad = unidad,
    fotoUrl = foto_url,
    fotoLocal = foto_local,
    fechaSiembra = fecha_siembra,
    estado = estado,
    notas = notas,
    totalActividades = total_actividades.toInt(),
    creadoEn = creado_en,
    syncEstado = sync_estado
)

fun ActividadDto.aDominio(): Actividad = Actividad(
    clientUuid = clientUuid,
    serverId = id,
    cultivoNombre = cultivoNombre,
    titulo = titulo,
    descripcion = descripcion,
    tipo = tipo,
    estado = estado,
    prioridad = prioridad,
    fechaProgramada = fechaProgramada,
    fechaCreacion = fechaCreacion ?: "",
    responsable = responsable,
    detalles = detalles.entries.associate { (clave, valor) ->
        clave to valor.toString().trim('"')
    },
    evidencias = evidencias.map {
        Evidencia(
            id = it.id,
            clientUuid = it.clientUuid,
            url = it.url,
            descripcion = it.descripcion
        )
    }
)

fun com.agrosoft.movil.db.Actividad.aDominio(): Actividad {
    val detalles = runCatching {
        jsonApp.decodeFromString<Map<String, String>>(detalles_json)
    }.getOrDefault(emptyMap())

    val evidenciasCache = runCatching {
        jsonApp.decodeFromString<List<EvidenciaCache>>(evidencias_json)
    }.getOrDefault(emptyList())

    val evidencias = evidenciasCache.map {
        Evidencia(url = it.url, descripcion = it.descripcion, local = it.local)
    }

    return Actividad(
        clientUuid = client_uuid,
        serverId = server_id?.toInt(),
        cultivoClientUuid = cultivo_client_uuid,
        cultivoNombre = cultivo_nombre,
        titulo = titulo,
        descripcion = descripcion,
        tipo = tipo,
        estado = estado,
        prioridad = prioridad,
        fechaProgramada = fecha_programada,
        fechaCreacion = fecha_creacion,
        responsable = responsable,
        detalles = detalles,
        evidencias = evidencias,
        fotoLocal = foto_local,
        syncEstado = sync_estado,
        ultimoError = ultimo_error
    )
}
