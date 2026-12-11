package com.agrosoft.movil.ui.actividades

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.movil.core.hoyIso
import com.agrosoft.movil.data.repository.ActividadRepository
import com.agrosoft.movil.data.repository.CultivoRepository
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.ui.components.Aviso
import com.agrosoft.movil.ui.components.BotonPrincipal
import com.agrosoft.movil.ui.components.BotonSecundario
import com.agrosoft.movil.ui.components.CampoTexto
import com.agrosoft.movil.ui.components.Chip
import com.agrosoft.movil.ui.components.DialogoApp
import com.agrosoft.movil.ui.components.Opcion
import com.agrosoft.movil.ui.components.SelectorFecha
import com.agrosoft.movil.ui.components.SelectorOpcion
import com.agrosoft.movil.ui.components.iconoActividad
import com.agrosoft.movil.ui.components.recordarSelectorFotos
import com.agrosoft.movil.ui.theme.Colores
import coil3.compose.AsyncImage

@Composable
fun RegistroActividadDialog(
    cultivoInicial: String?,
    onCerrar: () -> Unit,
    onGuardado: () -> Unit
) {
    val actividadRepo = remember { Grafo.koin.get<ActividadRepository>() }
    val cultivoRepo = remember { Grafo.koin.get<CultivoRepository>() }
    val vm: ActividadViewModel = viewModel { ActividadViewModel(actividadRepo, cultivoRepo) }
    val cultivos by vm.cultivos.collectAsState()

    var tipo by remember { mutableStateOf("riego") }
    var cultivoUuid by remember { mutableStateOf(cultivoInicial ?: "") }
    var fecha by remember { mutableStateOf(hoyIso()) }
    var titulo by remember { mutableStateOf(sugerenciaTitulo("riego")) }
    var descripcion by remember { mutableStateOf("") }
    var detalle1 by remember { mutableStateOf("") }
    var detalle2 by remember { mutableStateOf("") }
    var foto by remember { mutableStateOf<ByteArray?>(null) }
    var fotoDescripcion by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    val selectorFoto = recordarSelectorFotos { foto = it }
    val campos = camposDe(tipo)

    val opcionesCultivo = listOf(Opcion("", "Sin cultivo")) +
        cultivos.map { Opcion(it.clientUuid, it.nombre) }

    DialogoApp(titulo = "Registrar actividad", onCerrar = onCerrar) {
        Text(
            "¿Qué hiciste?",
            color = Colores.Texto,
            style = MaterialTheme.typography.titleMedium
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tiposActividad.chunked(2).forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    fila.forEach { item ->
                        Chip(
                            texto = item.etiqueta,
                            seleccionado = tipo == item.valor,
                            onClick = {
                                val sugeridoActual = sugerenciaTitulo(tipo)
                                val debeSugerir = titulo.isBlank() ||
                                    titulo == sugeridoActual ||
                                    tiposActividad.any { it.etiqueta == titulo }
                                tipo = item.valor
                                if (debeSugerir) titulo = sugerenciaTitulo(item.valor)
                                detalle1 = ""
                                detalle2 = ""
                            },
                            icono = iconoActividad(item.valor),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (fila.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(2.dp))
        SelectorOpcion(
            etiqueta = "Cultivo",
            valor = cultivoUuid,
            opciones = opcionesCultivo,
            onCambio = { cultivoUuid = it }
        )
        SelectorFecha(
            etiqueta = "Fecha de la actividad",
            valorIso = fecha,
            onCambio = { fecha = it }
        )
        CampoTexto(
            valor = titulo,
            onCambio = { titulo = it },
            etiqueta = "Título",
            marcador = "Ej. Riego por goteo en el lote 1"
        )
        CampoTexto(
            valor = descripcion,
            onCambio = { descripcion = it },
            etiqueta = "Descripción (opcional)",
            marcador = "Cuéntanos qué pasó",
            lineasMaximas = 3
        )

        Text(
            "Datos de ${tipoActividadNombre(tipo)}",
            color = Colores.TextoSecundario,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        CampoTexto(
            valor = detalle1,
            onCambio = { detalle1 = it },
            etiqueta = campos.etiqueta1,
            marcador = "Opcional"
        )
        if (campos.etiqueta2 != null) {
            CampoTexto(
                valor = detalle2,
                onCambio = { detalle2 = it },
                etiqueta = campos.etiqueta2,
                marcador = "Opcional"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (foto != null) {
                AsyncImage(
                    model = foto,
                    contentDescription = "Foto seleccionada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonSecundario(
                        texto = "Galería",
                        onClick = selectorFoto.desdeGaleria,
                        icono = Icons.Rounded.PhotoLibrary,
                        modifier = Modifier.weight(1f)
                    )
                    BotonSecundario(
                        texto = "Cámara",
                        onClick = selectorFoto.desdeCamara,
                        icono = Icons.Rounded.PhotoCamera,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        if (foto != null) {
            Text(
                "Foto lista. Usa los botones para cambiarla.",
                color = Colores.TextoTenue,
                fontSize = 12.sp
            )
            CampoTexto(
                valor = fotoDescripcion,
                onCambio = { fotoDescripcion = it },
                etiqueta = "Descripción de la foto (opcional)",
                marcador = "Ej. Hoja con manchas"
            )
        }

        val mensajeError = errorLocal ?: vm.error
        if (mensajeError != null) {
            Aviso(texto = mensajeError, color = Colores.Error)
        }

        BotonPrincipal(
            texto = "Guardar actividad",
            onClick = {
                if (titulo.isBlank()) {
                    errorLocal = "Escribe un título para la actividad."
                } else {
                    errorLocal = null
                    val detalles = buildMap {
                        detalle1.trim().takeIf { it.isNotBlank() }?.let { put(campos.clave1, it) }
                        campos.clave2?.let { clave ->
                            detalle2.trim().takeIf { it.isNotBlank() }?.let { put(clave, it) }
                        }
                    }
                    vm.registrar(
                        tipo = tipo,
                        titulo = titulo,
                        descripcion = descripcion,
                        cultivoClientUuid = cultivoUuid.ifBlank { null },
                        fecha = fecha,
                        detalles = detalles,
                        foto = foto,
                        fotoDescripcion = fotoDescripcion,
                        onListo = onGuardado
                    )
                }
            },
            cargando = vm.guardando,
            icono = Icons.Rounded.PhotoCamera
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.PhotoCamera,
                contentDescription = null,
                tint = Colores.TextoTenue,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "La actividad se guarda en tu teléfono y se sincroniza sola.",
                color = Colores.TextoTenue,
                fontSize = 12.sp
            )
        }
    }
}

private fun tipoActividadNombre(tipo: String): String =
    tiposActividad.firstOrNull { it.valor == tipo }?.etiqueta ?: "la actividad"
