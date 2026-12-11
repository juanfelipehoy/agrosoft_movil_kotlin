package com.agrosoft.movil.data.api

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class LoginRequest(val correo: String, val password: String)

@Serializable
data class RegistroRequest(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val password: String,
    val telefono: String = ""
)

@Serializable
data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val apellido: String = "",
    val nombreCompleto: String = "",
    val correo: String = "",
    val telefono: String = "",
    val rol: String = "USER",
    val avatarUrl: String? = null
)

@Serializable
data class AuthResponse(val token: String, val usuario: UsuarioDto)

@Serializable
data class ActualizarPerfilRequest(
    val nombre: String,
    val apellido: String,
    val telefono: String = ""
)

@Serializable
data class CultivoDto(
    val id: Int = 0,
    val clientUuid: String = "",
    val nombre: String,
    val variedad: String? = null,
    val areaHectareas: Double = 0.0,
    val unidad: String = "hectareas",
    val fotoUrl: String? = null,
    val fechaSiembra: String? = null,
    val estado: String = "creciendo",
    val notas: String? = null,
    val totalActividades: Int = 0,
    val creadoEn: String? = null
)

@Serializable
data class CrearCultivoRequest(
    val clientUuid: String,
    val nombre: String,
    val variedad: String? = null,
    val areaHectareas: Double = 0.0,
    val unidad: String = "hectareas",
    val fechaSiembra: String? = null,
    val estado: String = "creciendo",
    val notas: String? = null
)

@Serializable
data class EvidenciaDto(
    val id: Int = 0,
    val clientUuid: String? = null,
    val url: String? = null,
    val tipo: String = "foto",
    val descripcion: String = ""
)

@Serializable
data class ActividadDto(
    val id: Int = 0,
    val clientUuid: String = "",
    val cultivoId: Int? = null,
    val cultivoNombre: String? = null,
    val titulo: String,
    val descripcion: String = "",
    val tipo: String,
    val estado: String = "realizada",
    val prioridad: String = "media",
    val fechaProgramada: String? = null,
    val fechaCreacion: String? = null,
    val responsable: String = "",
    val unidad: String? = null,
    val detalles: JsonObject = JsonObject(emptyMap()),
    val evidencias: List<EvidenciaDto> = emptyList()
)

@Serializable
data class CrearActividadRequest(
    val clientUuid: String,
    val tipo: String,
    val titulo: String,
    val descripcion: String = "",
    val cultivoId: Int? = null,
    val fechaProgramada: String? = null,
    val estado: String = "realizada",
    val prioridad: String = "media",
    val unidad: String? = null,
    val detalles: Map<String, String> = emptyMap()
)

@Serializable
data class MensajeDto(val mensaje: String = "")

@Serializable
data class CorreoExisteDto(
    val existe: Boolean = false,
    val telefono: String = "",
    val telefonoValido: Boolean? = null
)

@Serializable
data class ResumenDto(
    val cultivosActivos: Int = 0,
    val actividadesMes: Int = 0,
    val pendientes: Int = 0,
    val actividadesSemana: Int = 0,
    val porTipo: List<ConteoDto> = emptyList(),
    val recientes: List<ActividadDto> = emptyList()
)

@Serializable
data class ConteoDto(val tipo: String, val total: Int = 0)

@Serializable
data class ErrorDto(val error: String = "")
