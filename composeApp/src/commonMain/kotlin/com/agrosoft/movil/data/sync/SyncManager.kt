package com.agrosoft.movil.data.sync

import com.agrosoft.movil.core.hoyIso
import com.agrosoft.movil.core.nuevoUuid
import com.agrosoft.movil.data.api.AgroApi
import com.agrosoft.movil.data.api.ApiError
import com.agrosoft.movil.data.api.CrearActividadRequest
import com.agrosoft.movil.data.api.CrearCultivoRequest
import com.agrosoft.movil.data.api.mensajeUsuario
import com.agrosoft.movil.data.local.EvidenciaCache
import com.agrosoft.movil.data.local.jsonApp
import com.agrosoft.movil.data.photos.PhotoStore
import com.agrosoft.movil.data.settings.SettingsStore
import com.agrosoft.movil.db.AgroSoftDB
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

data class ResultadoSync(
    val enviadas: Int = 0,
    val descargadas: Int = 0,
    val errores: Int = 0,
    val mensaje: String = "",
    val exito: Boolean = false
)

class SyncManager(
    private val db: AgroSoftDB,
    private val api: AgroApi,
    private val settings: SettingsStore,
    private val fotos: PhotoStore
) {
    private val mutex = Mutex()

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando

    private val _ultimoResultado = MutableStateFlow<ResultadoSync?>(null)
    val ultimoResultado: StateFlow<ResultadoSync?> = _ultimoResultado

    suspend fun sincronizar(): ResultadoSync = withContext(Dispatchers.Default) {
        mutex.withLock {
            if (settings.tokenActual() == null) {
                return@withLock ResultadoSync(
                    mensaje = "Inicia sesion para sincronizar.",
                    exito = false
                )
            }
            if (!api.salud()) {
                return@withLock ResultadoSync(
                    mensaje = "Sin conexion. Tus datos estan guardados en el telefono y se sincronizaran luego.",
                    exito = false
                )
            }
            _sincronizando.value = true
            var enviadas = 0
            var eliminadas = 0
            var errores = 0
            try {
                // 0. Borrar en el servidor lo que el usuario eliminó sin conexión.
                db.agroSoftQueries.selectCultivosEliminados().executeAsList().forEach { cultivo ->
                    val id = cultivo.server_id?.toInt() ?: return@forEach
                    try {
                        api.eliminarCultivo(id)
                        db.agroSoftQueries.eliminarCultivoPorUuid(cultivo.client_uuid)
                        eliminadas++
                    } catch (error: ApiError) {
                        // 404: ya no existe en el servidor (borrado en cascada).
                        if (error.codigo == 404) {
                            db.agroSoftQueries.eliminarCultivoPorUuid(cultivo.client_uuid)
                            eliminadas++
                        }
                    } catch (_: Exception) {
                        // Sin conexión: se reintenta en la próxima sincronización.
                    }
                }
                db.agroSoftQueries.selectActividadesEliminadas().executeAsList().forEach { actividad ->
                    val id = actividad.server_id?.toInt() ?: return@forEach
                    try {
                        api.eliminarActividad(id)
                        db.agroSoftQueries.eliminarActividadPorUuid(actividad.client_uuid)
                        eliminadas++
                    } catch (error: ApiError) {
                        if (error.codigo == 404) {
                            db.agroSoftQueries.eliminarActividadPorUuid(actividad.client_uuid)
                            eliminadas++
                        }
                    } catch (_: Exception) {
                        // Sin conexión: se reintenta en la próxima sincronización.
                    }
                }

                // 1. Subir cultivos creados o editados sin conexion.
                db.agroSoftQueries.selectCultivosPendientes().executeAsList().forEach { cultivo ->
                    try {
                        val peticion = CrearCultivoRequest(
                            clientUuid = cultivo.client_uuid,
                            nombre = cultivo.nombre,
                            variedad = cultivo.variedad,
                            areaHectareas = cultivo.area.toDouble(),
                            unidad = cultivo.unidad,
                            fechaSiembra = cultivo.fecha_siembra,
                            estado = cultivo.estado,
                            notas = cultivo.notas
                        )
                        val remoto = if (cultivo.server_id == null) {
                            api.crearCultivo(peticion)
                        } else {
                            api.actualizarCultivo(cultivo.server_id.toInt(), peticion)
                        }
                        db.agroSoftQueries.marcarCultivoSincronizado(
                            serverId = remoto.id.toLong(),
                            clientUuid = cultivo.client_uuid
                        )
                        enviadas++

                        val ruta = cultivo.foto_local
                        if (ruta != null) {
                            val bytes = fotos.leer(ruta)
                            if (bytes != null) {
                                val conFoto = api.subirFotoCultivo(remoto.id, bytes)
                                db.agroSoftQueries.actualizarFotoCultivo(
                                    fotoUrl = conFoto.fotoUrl,
                                    clientUuid = cultivo.client_uuid
                                )
                            }
                        }
                    } catch (error: Exception) {
                        db.agroSoftQueries.marcarCultivoError(cultivo.client_uuid)
                        errores++
                    }
                }

                // 2. Subir actividades pendientes (idempotentes por client_uuid).
                db.agroSoftQueries.selectActividadesPendientes(60).executeAsList().forEach { actividad ->
                    val cultivo = actividad.cultivo_client_uuid?.let {
                        db.agroSoftQueries.selectCultivoPorUuid(it).executeAsOneOrNull()
                    }
                    if (actividad.cultivo_client_uuid != null && cultivo?.server_id == null) {
                        return@forEach
                    }
                    try {
                        val detalles = runCatching {
                            jsonApp.decodeFromString<Map<String, String>>(actividad.detalles_json)
                        }.getOrDefault(emptyMap())

                        val creada = api.crearActividad(
                            CrearActividadRequest(
                                clientUuid = actividad.client_uuid,
                                tipo = actividad.tipo,
                                titulo = actividad.titulo,
                                descripcion = actividad.descripcion,
                                cultivoId = cultivo?.server_id?.toInt(),
                                fechaProgramada = actividad.fecha_programada,
                                estado = actividad.estado,
                                prioridad = actividad.prioridad,
                                detalles = detalles
                            )
                        )

                        var evidencias = runCatching {
                            jsonApp.decodeFromString<List<EvidenciaCache>>(actividad.evidencias_json)
                        }.getOrDefault(emptyList())
                        var fotoSubida = actividad.foto_subida != 0L

                        val ruta = actividad.foto_local
                        if (!fotoSubida && ruta != null) {
                            val bytes = fotos.leer(ruta)
                            if (bytes != null) {
                                val evidencia = api.subirEvidencia(
                                    actividadId = creada.id,
                                    clientUuid = actividad.foto_client_uuid ?: nuevoUuid(),
                                    descripcion = actividad.foto_descripcion ?: "",
                                    bytes = bytes
                                )
                                evidencias = evidencias + EvidenciaCache(
                                    url = evidencia.url,
                                    descripcion = evidencia.descripcion,
                                    local = false
                                )
                                fotoSubida = true
                            }
                        }

                        db.agroSoftQueries.marcarActividadSincronizada(
                            serverId = creada.id.toLong(),
                            cultivoUuid = cultivo?.client_uuid ?: actividad.cultivo_client_uuid,
                            cultivoNombre = creada.cultivoNombre ?: actividad.cultivo_nombre,
                            evidenciasJson = jsonApp.encodeToString(evidencias),
                            fotoSubida = if (fotoSubida) 1L else 0L,
                            clientUuid = actividad.client_uuid
                        )
                        enviadas++
                    } catch (error: Exception) {
                        db.agroSoftQueries.marcarActividadError(
                            error = error.mensajeUsuario(),
                            clientUuid = actividad.client_uuid
                        )
                        errores++
                    }
                }

                // 3. Descargar los datos actualizados del servidor.
                val cultivosRemotos = api.cultivos()
                val uuidPorServidor = cultivosRemotos.associate { it.id to it.clientUuid }
                db.transaction {
                    db.agroSoftQueries.eliminarCultivosSincronizados()
                    cultivosRemotos.forEach { cultivo ->
                        val creadoEn = cultivo.creadoEn ?: hoyIso()
                        db.agroSoftQueries.insertarCultivoRemoto(
                            clientUuid = cultivo.clientUuid,
                            serverId = cultivo.id.toLong(),
                            nombre = cultivo.nombre,
                            variedad = cultivo.variedad,
                            area = cultivo.areaHectareas,
                            unidad = cultivo.unidad,
                            fotoUrl = cultivo.fotoUrl,
                            fechaSiembra = cultivo.fechaSiembra,
                            estado = cultivo.estado,
                            notas = cultivo.notas,
                            totalActividades = cultivo.totalActividades.toLong(),
                            creadoEn = creadoEn
                        )
                        db.agroSoftQueries.actualizarCultivoRemoto(
                            clientUuid = cultivo.clientUuid,
                            serverId = cultivo.id.toLong(),
                            nombre = cultivo.nombre,
                            variedad = cultivo.variedad,
                            area = cultivo.areaHectareas,
                            unidad = cultivo.unidad,
                            fotoUrl = cultivo.fotoUrl,
                            fechaSiembra = cultivo.fechaSiembra,
                            estado = cultivo.estado,
                            notas = cultivo.notas,
                            totalActividades = cultivo.totalActividades.toLong(),
                            creadoEn = creadoEn
                        )
                    }
                }

                val actividadesRemotas = api.actividades()
                db.transaction {
                    db.agroSoftQueries.eliminarActividadesSincronizadas()
                    actividadesRemotas.forEach { actividad ->
                        // Las actividades creadas desde la web/escritorio no tienen
                        // client_uuid; usamos una llave estable derivada del id del
                        // servidor para que no choquen entre si en la base local.
                        val claveLocal = actividad.clientUuid.ifBlank { "srv-${actividad.id}" }
                        val cultivoClientUuid = actividad.cultivoId?.let { uuidPorServidor[it] }
                        val fechaCreacion = actividad.fechaCreacion ?: Clock.System.now().toString()
                        val detallesJson = jsonApp.encodeToString(
                            actividad.detalles.entries.associate { (clave, valor) ->
                                clave to valor.toString().trim('"')
                            }
                        )
                        val evidenciasJson = jsonApp.encodeToString(
                            actividad.evidencias.map {
                                EvidenciaCache(it.url, it.descripcion, false)
                            }
                        )
                        db.agroSoftQueries.insertarActividadRemota(
                            clientUuid = claveLocal,
                            serverId = actividad.id.toLong(),
                            cultivoClientUuid = cultivoClientUuid,
                            cultivoNombre = actividad.cultivoNombre,
                            titulo = actividad.titulo,
                            descripcion = actividad.descripcion,
                            tipo = actividad.tipo,
                            estado = actividad.estado,
                            prioridad = actividad.prioridad,
                            fechaProgramada = actividad.fechaProgramada,
                            fechaCreacion = fechaCreacion,
                            responsable = actividad.responsable,
                            detallesJson = detallesJson,
                            evidenciasJson = evidenciasJson
                        )
                        db.agroSoftQueries.actualizarActividadRemota(
                            clientUuid = claveLocal,
                            serverId = actividad.id.toLong(),
                            cultivoClientUuid = cultivoClientUuid,
                            cultivoNombre = actividad.cultivoNombre,
                            titulo = actividad.titulo,
                            descripcion = actividad.descripcion,
                            tipo = actividad.tipo,
                            estado = actividad.estado,
                            prioridad = actividad.prioridad,
                            fechaProgramada = actividad.fechaProgramada,
                            fechaCreacion = fechaCreacion,
                            responsable = actividad.responsable,
                            detallesJson = detallesJson,
                            evidenciasJson = evidenciasJson
                        )
                    }
                }

                settings.marcarSync(Clock.System.now().toString())
                val mensaje = when {
                    errores > 0 ->
                        "Guardamos todo en el telefono. $errores registro(s) se enviaran luego."
                    enviadas > 0 -> "Listo. Enviamos $enviadas registro(s) al servidor."
                    eliminadas > 0 -> "Listo. Eliminamos $eliminadas registro(s)."
                    else -> "Todo esta actualizado."
                }
                ResultadoSync(
                    enviadas = enviadas,
                    descargadas = cultivosRemotos.size + actividadesRemotas.size,
                    errores = errores,
                    mensaje = mensaje,
                    exito = errores == 0
                ).also { _ultimoResultado.value = it }
            } catch (error: Exception) {
                val resultado = ResultadoSync(
                    enviadas = enviadas,
                    errores = errores + 1,
                    mensaje = error.mensajeUsuario(),
                    exito = false
                )
                _ultimoResultado.value = resultado
                resultado
            } finally {
                _sincronizando.value = false
            }
        }
    }
}
