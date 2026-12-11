package com.agrosoft.movil.ui.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.agrosoft.movil.core.fechaLarga
import com.agrosoft.movil.core.fechaRelativa
import com.agrosoft.movil.core.hoyIso
import com.agrosoft.movil.data.repository.ActividadRepository
import com.agrosoft.movil.data.repository.AuthRepository
import com.agrosoft.movil.data.repository.CultivoRepository
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.domain.Actividad
import com.agrosoft.movil.domain.Cultivo
import com.agrosoft.movil.domain.Usuario
import com.agrosoft.movil.ui.components.Aviso
import com.agrosoft.movil.ui.components.BotonPrincipal
import com.agrosoft.movil.ui.components.EtiquetaEstado
import com.agrosoft.movil.ui.components.InicialAvatar
import com.agrosoft.movil.ui.components.iconoActividad
import com.agrosoft.movil.ui.theme.Colores
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun PantallaInicio(
    usuario: Usuario,
    sincronizando: Boolean,
    onRegistrar: () -> Unit,
    onVerCultivos: () -> Unit,
    onVerHistorial: () -> Unit,
    onSincronizar: () -> Unit
) {
    val actividades = remember { Grafo.koin.get<ActividadRepository>() }
    val cultivosRepo = remember { Grafo.koin.get<CultivoRepository>() }
    val auth = remember { Grafo.koin.get<AuthRepository>() }
    val vm: InicioViewModel = viewModel { InicioViewModel(actividades, cultivosRepo, auth) }

    val resumen by vm.resumen.collectAsState()
    val recientes by vm.recientes.collectAsState()
    val cultivos by vm.cultivos.collectAsState()

    val hora = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
    val saludo = when {
        hora < 12 -> "Buenos dias"
        hora < 19 -> "Buenas tardes"
        else -> "Buenas noches"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "$saludo, ${usuario.nombre.ifBlank { "agricultor" }}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Colores.Texto,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        fechaLarga(hoyIso()).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = Colores.TextoSecundario
                    )
                }
                Spacer(Modifier.width(12.dp))
                InicialAvatar(usuario.nombreCompleto, tamano = 46)
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Colores.VerdeOscuro, Color(0xFF18392B))
                        )
                    )
                    .border(1.dp, Colores.Verde.copy(alpha = 0.25f), RoundedCornerShape(26.dp))
                    .padding(22.dp)
            ) {
                Icon(
                    Icons.Rounded.Agriculture,
                    contentDescription = null,
                    tint = Colores.Verde.copy(alpha = 0.18f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(82.dp)
                )
                Column(Modifier.padding(end = 40.dp)) {
                    Text(
                        "¿Que hiciste hoy en el campo?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Colores.Texto
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Anota siembras, riegos, cosechas y todo lo que pasa en tu finca.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Colores.Menta
                    )
                    Spacer(Modifier.height(18.dp))
                    BotonPrincipal(
                        texto = "Registrar actividad",
                        onClick = onRegistrar,
                        icono = Icons.Rounded.Add
                    )
                }
            }
        }

        if (resumen.pendientesSync > 0) {
            item {
                Aviso(
                    texto = if (resumen.pendientesSync == 1) {
                        "1 registro esta guardado en el telefono. Se enviara cuando tengas internet."
                    } else {
                        "${resumen.pendientesSync} registros estan guardados en el telefono. Se enviaran cuando tengas internet."
                    },
                    color = Colores.Advertencia,
                    icono = Icons.Rounded.CloudOff
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniDato(
                    valor = resumen.cultivosActivos.toString(),
                    etiqueta = "Cultivos",
                    modifier = Modifier.weight(1f)
                )
                MiniDato(
                    valor = resumen.actividadesTotales.toString(),
                    etiqueta = "Actividades",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Tus cultivos",
                    style = MaterialTheme.typography.titleLarge,
                    color = Colores.Texto
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (sincronizando) {
                        Text(
                            "Sincronizando...",
                            color = Colores.TextoSecundario,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    TextButton(onClick = { if (!sincronizando) onSincronizar() }) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = Colores.Menta,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Actualizar", color = Colores.Menta, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            if (cultivos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Colores.Superficie)
                        .border(1.dp, Colores.Borde, RoundedCornerShape(20.dp))
                        .padding(22.dp)
                ) {
                    Column {
                        Text(
                            "Tu primer cultivo",
                            color = Colores.Texto,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Agrega un cultivo para llevar su historial completo.",
                            color = Colores.TextoSecundario,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        TextButton(onClick = onVerCultivos) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Ir a Cultivos", color = Colores.Verde)
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = Colores.Verde,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(cultivos, key = { it.clientUuid }) { cultivo ->
                        TarjetaCultivoHome(cultivo, onVerCultivos)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Ultimos registros",
                    style = MaterialTheme.typography.titleLarge,
                    color = Colores.Texto
                )
                TextButton(onClick = onVerHistorial) {
                    Text("Ver todo", color = Colores.Menta, fontSize = 14.sp)
                }
            }
        }

        if (recientes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Colores.Superficie)
                        .padding(22.dp)
                ) {
                    Text(
                        "Todavia no hay actividades. Toca \"Registrar actividad\" para empezar.",
                        color = Colores.TextoSecundario,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            items(recientes, key = { it.clientUuid }) { actividad ->
                FilaActividadHome(actividad)
            }
        }

        item {
            Text(
                "Los datos se guardan en tu telefono y se sincronizan solos.",
                color = Colores.TextoTenue,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MiniDato(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Colores.Superficie)
            .border(1.dp, Colores.Borde, RoundedCornerShape(18.dp))
            .padding(vertical = 14.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            valor,
            color = Colores.Verde,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            etiqueta,
            color = Colores.TextoSecundario,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun TarjetaCultivoHome(cultivo: Cultivo, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(168.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Colores.Superficie)
            .border(1.dp, Colores.Borde, RoundedCornerShape(20.dp))
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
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
                tint = Colores.Verde.copy(alpha = 0.5f),
                modifier = Modifier.size(34.dp)
            )
            if (cultivo.fotoMostrar != null) {
                AsyncImage(
                    model = cultivo.fotoMostrar,
                    contentDescription = "Foto de ${cultivo.nombre}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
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
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = onClick,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.height(30.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ver cultivo", color = Colores.Menta, fontSize = 12.sp)
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Colores.Menta,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun FilaActividadHome(actividad: Actividad) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Colores.Superficie)
            .border(1.dp, Colores.Borde, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Colores.SuperficieAlta),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                iconoActividad(actividad.tipo),
                contentDescription = null,
                tint = Colores.Verde,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                actividad.titulo,
                color = Colores.Texto,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                listOfNotNull(
                    actividad.cultivoNombre,
                    fechaRelativa(actividad.fechaCreacion)
                ).joinToString(" · "),
                color = Colores.TextoTenue,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
        if (actividad.pendienteSync) {
            EtiquetaEstado("Guardado", Colores.Advertencia)
        }
    }
}
