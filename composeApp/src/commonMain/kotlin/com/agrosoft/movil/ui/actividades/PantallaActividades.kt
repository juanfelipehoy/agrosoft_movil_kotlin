package com.agrosoft.movil.ui.actividades

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.movil.data.repository.ActividadRepository
import com.agrosoft.movil.data.repository.CultivoRepository
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.domain.Actividad
import com.agrosoft.movil.ui.components.Aviso
import com.agrosoft.movil.ui.components.BotonPrincipal
import com.agrosoft.movil.ui.components.CampoTexto
import com.agrosoft.movil.ui.components.Chip
import com.agrosoft.movil.ui.components.Encabezado
import com.agrosoft.movil.ui.components.EstadoVacio
import com.agrosoft.movil.ui.components.iconoActividad
import com.agrosoft.movil.ui.theme.Colores

@Composable
fun PantallaActividades(
    sincronizando: Boolean,
    onRegistrar: () -> Unit,
    onSincronizar: () -> Unit
) {
    val actividadRepo = remember { Grafo.koin.get<ActividadRepository>() }
    val cultivoRepo = remember { Grafo.koin.get<CultivoRepository>() }
    val vm: ActividadViewModel = viewModel { ActividadViewModel(actividadRepo, cultivoRepo) }

    val actividades by vm.actividades.collectAsState()
    val resumen by vm.resumen.collectAsState()

    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("todos") }
    var detalle by remember { mutableStateOf<Actividad?>(null) }

    val visibles = actividades
        .filter { filtro == "todos" || it.tipo.equals(filtro, ignoreCase = true) }
        .filter {
            busqueda.isBlank() ||
                it.titulo.contains(busqueda, ignoreCase = true) ||
                it.descripcion.contains(busqueda, ignoreCase = true) ||
                (it.cultivoNombre ?: "").contains(busqueda, ignoreCase = true)
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Encabezado(
                titulo = "Actividades",
                subtitulo = "${actividades.size} registros"
            )
        }

        item {
            BotonPrincipal(
                texto = "Registrar una actividad",
                onClick = onRegistrar,
                icono = Icons.Rounded.Add
            )
        }

        if (resumen.pendientesSync > 0) {
            item {
                Aviso(
                    texto = "Tienes ${resumen.pendientesSync} registro(s) guardados en el teléfono esperando internet.",
                    color = Colores.Advertencia,
                    icono = Icons.Rounded.CloudOff
                )
            }
        }

        item {
            CampoTexto(
                valor = busqueda,
                onCambio = { busqueda = it },
                etiqueta = "Buscar actividad",
                marcador = "Título, cultivo o descripción",
                iconoFinal = {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Colores.TextoTenue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Chip(
                        texto = "Todas",
                        seleccionado = filtro == "todos",
                        onClick = { filtro = "todos" }
                    )
                }
                items(tiposActividad.size) { indice ->
                    val tipo = tiposActividad[indice]
                    Chip(
                        texto = tipo.etiqueta,
                        seleccionado = filtro == tipo.valor,
                        onClick = { filtro = tipo.valor },
                        icono = iconoActividad(tipo.valor)
                    )
                }
            }
        }

        item {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { if (!sincronizando) onSincronizar() }) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = Colores.Menta,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        if (sincronizando) "Sincronizando..." else "Actualizar",
                        color = Colores.Menta,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (visibles.isEmpty()) {
            item {
                EstadoVacio(
                    icono = Icons.AutoMirrored.Rounded.Assignment,
                    titulo = "No hay actividades",
                    mensaje = "Registra lo que haces en tu finca y quedará guardado aquí."
                )
            }
        } else {
            items(visibles, key = { it.clientUuid }) { actividad ->
                FilaActividad(actividad = actividad, onClick = { detalle = actividad })
            }
        }
    }

    detalle?.let { actividad ->
        DialogoDetalleActividad(
            actividad = actividad,
            onCerrar = { detalle = null },
            onEliminar = {
                vm.eliminar(actividad.clientUuid) { detalle = null }
            }
        )
    }
}
