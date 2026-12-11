package com.agrosoft.movil.ui.cultivos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.agrosoft.movil.core.fechaLarga
import com.agrosoft.movil.core.hoyIso
import com.agrosoft.movil.data.api.mensajeUsuario
import com.agrosoft.movil.data.repository.CultivoRepository
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.domain.Cultivo
import com.agrosoft.movil.ui.components.Aviso
import com.agrosoft.movil.ui.components.BotonPrincipal
import com.agrosoft.movil.ui.components.BotonSecundario
import com.agrosoft.movil.ui.components.CampoTexto
import com.agrosoft.movil.ui.components.Chip
import com.agrosoft.movil.ui.components.DialogoApp
import com.agrosoft.movil.ui.components.DialogoConfirmacion
import com.agrosoft.movil.ui.components.Encabezado
import com.agrosoft.movil.ui.components.EstadoVacio
import com.agrosoft.movil.ui.components.EtiquetaEstado
import com.agrosoft.movil.ui.components.FilaDato
import com.agrosoft.movil.ui.components.Opcion
import com.agrosoft.movil.ui.components.SelectorFecha
import com.agrosoft.movil.ui.components.SelectorOpcion
import com.agrosoft.movil.ui.components.recordarSelectorFotos
import com.agrosoft.movil.ui.theme.Colores
import kotlinx.coroutines.launch

private val estadosFiltro = listOf(
    "Todos" to "Todos",
    "creciendo" to "Creciendo",
    "floracion" to "En floracion",
    "cosechado" to "Cosechados"
)

@Composable
fun PantallaCultivos(
    sincronizando: Boolean,
    onRegistrarActividad: (String) -> Unit
) {
    val repo = remember { Grafo.koin.get<CultivoRepository>() }
    val vm: CultivoViewModel = viewModel { CultivoViewModel(repo) }
    val cultivos by vm.cultivos.collectAsState()

    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }
    var mostrarNuevo by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Cultivo?>(null) }
    var detalle by remember { mutableStateOf<Cultivo?>(null) }

    val visibles = cultivos
        .filter { cultivo ->
            filtro == "Todos" || cultivo.estado.equals(filtro, ignoreCase = true)
        }
        .filter { cultivo ->
            busqueda.isBlank() ||
                cultivo.nombre.contains(busqueda, ignoreCase = true) ||
                (cultivo.variedad ?: "").contains(busqueda, ignoreCase = true)
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(18.dp))
        Encabezado(
            titulo = "Cultivos",
            subtitulo = "${cultivos.size} en tu finca",
            accion = {
                BotonSecundario(
                    texto = "Nuevo",
                    onClick = { mostrarNuevo = true },
                    icono = Icons.Rounded.Add
                )
            }
        )
        Spacer(Modifier.height(14.dp))
        CampoTexto(
            valor = busqueda,
            onCambio = { busqueda = it },
            etiqueta = "Buscar cultivo",
            marcador = "Nombre o variedad",
            iconoFinal = {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Colores.TextoTenue,
                    modifier = Modifier.size(20.dp)
                )
            }
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(estadosFiltro.size) { indice ->
                val (valor, etiqueta) = estadosFiltro[indice]
                Chip(
                    texto = etiqueta,
                    seleccionado = filtro == valor,
                    onClick = { filtro = valor }
                )
            }
        }
        if (sincronizando) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Actualizando cultivos...",
                color = Colores.TextoSecundario,
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.height(4.dp))

        if (visibles.isEmpty()) {
            EstadoVacio(
                icono = Icons.Rounded.Agriculture,
                titulo = if (busqueda.isBlank()) "Aun no tienes cultivos" else "Sin resultados",
                mensaje = if (busqueda.isBlank()) {
                    "Toca \"Nuevo\" para agregar tu primer cultivo y empezar su historia."
                } else {
                    "Prueba con otro nombre o cambia el filtro."
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(visibles, key = { it.clientUuid }) { cultivo ->
                    TarjetaCultivo(
                        cultivo = cultivo,
                        onClick = { detalle = cultivo }
                    )
                }
            }
        }
    }

    if (mostrarNuevo) {
        DialogoCultivoFormulario(
            vm = vm,
            existente = null,
            onCerrar = { mostrarNuevo = false },
            onGuardado = { mostrarNuevo = false }
        )
    }

    editando?.let { cultivo ->
        DialogoCultivoFormulario(
            vm = vm,
            existente = cultivo,
            onCerrar = { editando = null },
            onGuardado = {
                editando = null
                detalle = null
            }
        )
    }

    detalle?.let { cultivo ->
        DialogoDetalleCultivo(
            cultivo = cultivo,
            onCerrar = { detalle = null },
            onEditar = {
                detalle = null
                editando = cultivo
            },
            onRegistrar = {
                detalle = null
                onRegistrarActividad(cultivo.clientUuid)
            },
            onEliminar = {
                vm.eliminar(cultivo.clientUuid) {
                    detalle = null
                    editando = null
                }
            }
        )
    }
}

@Composable
private fun TarjetaCultivo(cultivo: Cultivo, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Colores.Superficie)
            .border(1.dp, Colores.Borde, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Colores.VerdeOscuro, Color(0xFF10241B))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Agriculture,
                contentDescription = null,
                tint = Colores.Verde.copy(alpha = 0.45f),
                modifier = Modifier.size(38.dp)
            )
            if (cultivo.fotoMostrar != null) {
                AsyncImage(
                    model = cultivo.fotoMostrar,
                    contentDescription = "Foto de ${cultivo.nombre}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (cultivo.pendienteSync) {
                Box(Modifier.align(Alignment.TopEnd).padding(6.dp)) {
                    EtiquetaEstado("Guardado", Colores.Advertencia)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            cultivo.nombre,
            color = Colores.Texto,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            cultivo.variedad?.takeIf { it.isNotBlank() } ?: "Sin variedad",
            color = Colores.TextoSecundario,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EtiquetaEstado(cultivo.estadoLegible, colorEstado(cultivo.estado))
        }
    }
}

@Composable
private fun DialogoDetalleCultivo(
    cultivo: Cultivo,
    onCerrar: () -> Unit,
    onEditar: () -> Unit,
    onRegistrar: () -> Unit,
    onEliminar: () -> Unit
) {
    var confirmar by remember { mutableStateOf(false) }

    DialogoApp(
        titulo = cultivo.nombre,
        onCerrar = onCerrar,
        encabezadoExtra = {
            TextButton(onClick = onEditar) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = Colores.Menta, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Editar", color = Colores.Menta, fontSize = 13.sp)
            }
        }
    ) {
        if (cultivo.fotoMostrar != null) {
            AsyncImage(
                model = cultivo.fotoMostrar,
                contentDescription = "Foto de ${cultivo.nombre}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Colores.VerdeOscuro),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Agriculture,
                    contentDescription = null,
                    tint = Colores.Verde,
                    modifier = Modifier.size(52.dp)
                )
            }
        }

        FilaDato("Estado", cultivo.estadoLegible, Icons.Rounded.Spa)
        FilaDato("Variedad", cultivo.variedad?.takeIf { it.isNotBlank() } ?: "Sin variedad")
        FilaDato(
            "Siembra",
            if (cultivo.fechaSiembra.isNullOrBlank()) "Sin fecha" else fechaLarga(cultivo.fechaSiembra),
            Icons.Rounded.CalendarMonth
        )
        FilaDato("Actividades", cultivo.totalActividades.toString())

        if (!cultivo.notas.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text("Notas", color = Colores.TextoSecundario, fontSize = 13.sp)
            Text(cultivo.notas!!, color = Colores.Texto, fontSize = 15.sp)
        }

        Spacer(Modifier.height(8.dp))
        BotonPrincipal(
            texto = "Registrar actividad",
            onClick = onRegistrar,
            icono = Icons.Rounded.Add
        )

        Spacer(Modifier.height(4.dp))
        TextButton(onClick = { confirmar = true }) {
            Icon(
                Icons.Rounded.Delete,
                contentDescription = null,
                tint = Colores.Error,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Eliminar cultivo",
                color = Colores.Error,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }

    if (confirmar) {
        DialogoConfirmacion(
            titulo = "Eliminar cultivo",
            mensaje = "Se eliminará \"${cultivo.nombre}\" y todas sus actividades del teléfono y del servidor.",
            onConfirmar = {
                confirmar = false
                onEliminar()
            },
            onCerrar = { confirmar = false }
        )
    }
}

@Composable
private fun DialogoCultivoFormulario(
    vm: CultivoViewModel,
    existente: Cultivo?,
    onCerrar: () -> Unit,
    onGuardado: () -> Unit
) {
    var nombre by remember { mutableStateOf(existente?.nombre ?: "") }
    var variedad by remember { mutableStateOf(existente?.variedad ?: "") }
    var fechaSiembra by remember { mutableStateOf(existente?.fechaSiembra ?: hoyIso()) }
    var estado by remember { mutableStateOf(existente?.estado ?: "creciendo") }
    var notas by remember { mutableStateOf(existente?.notas ?: "") }
    var foto by remember { mutableStateOf<ByteArray?>(null) }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    val selectorFoto = recordarSelectorFotos { bytes -> foto = bytes }
    val estados = listOf(
        Opcion("creciendo", "Creciendo"),
        Opcion("floracion", "En floracion"),
        Opcion("cosechado", "Cosechado"),
        Opcion("enfermo", "Requiere atencion")
    )

    DialogoApp(
        titulo = if (existente == null) "Nuevo cultivo" else "Editar cultivo",
        onCerrar = onCerrar
    ) {
        CampoTexto(
            valor = nombre,
            onCambio = { nombre = it },
            etiqueta = "Nombre del cultivo",
            marcador = "Ej. Maiz, Cafe, Yuca"
        )
        CampoTexto(
            valor = variedad,
            onCambio = { variedad = it },
            etiqueta = "Variedad (opcional)",
            marcador = "Ej. Criollo"
        )
        SelectorFecha(
            etiqueta = "Fecha de siembra",
            valorIso = fechaSiembra,
            onCambio = { fechaSiembra = it }
        )
        if (existente != null) {
            SelectorOpcion(
                etiqueta = "Estado",
                valor = estado,
                opciones = estados,
                onCambio = { estado = it }
            )
        }
        CampoTexto(
            valor = notas,
            onCambio = { notas = it },
            etiqueta = "Notas (opcional)",
            marcador = "Observaciones del cultivo",
            lineasMaximas = 3
        )

        if (existente?.fotoMostrar != null && foto == null) {
            AsyncImage(
                model = existente.fotoMostrar,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(16.dp))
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
        }

        val mensajeError = errorLocal ?: vm.error
        if (mensajeError != null) {
            Aviso(texto = mensajeError, color = Colores.Error)
        }

        BotonPrincipal(
            texto = if (existente == null) "Guardar cultivo" else "Guardar cambios",
            onClick = {
                when {
                    nombre.isBlank() -> errorLocal = "Escribe el nombre del cultivo."
                    else -> {
                        errorLocal = null
                        val area = existente?.area ?: 0.0
                        val unidad = existente?.unidad ?: "hectareas"
                        if (existente == null) {
                            vm.crear(
                                nombre = nombre,
                                variedad = variedad,
                                area = area,
                                unidad = unidad,
                                fechaSiembra = fechaSiembra,
                                notas = notas,
                                foto = foto,
                                onListo = onGuardado
                            )
                        } else {
                            vm.actualizar(
                                cultivo = existente,
                                nombre = nombre,
                                variedad = variedad,
                                area = area,
                                unidad = unidad,
                                fechaSiembra = fechaSiembra,
                                estado = estado,
                                notas = notas,
                                foto = foto,
                                onListo = onGuardado
                            )
                        }
                    }
                }
            },
            cargando = vm.guardando
        )
    }
}

private fun colorEstado(estado: String): Color = when (estado.lowercase()) {
    "creciendo" -> Colores.Verde
    "floracion" -> Colores.Menta
    "cosechado" -> Colores.Azul
    "enfermo" -> Colores.Advertencia
    else -> Colores.TextoSecundario
}
