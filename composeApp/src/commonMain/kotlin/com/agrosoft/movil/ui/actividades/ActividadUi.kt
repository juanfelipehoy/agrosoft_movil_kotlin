package com.agrosoft.movil.ui.actividades

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.agrosoft.movil.core.fechaLarga
import com.agrosoft.movil.core.fechaRelativa
import com.agrosoft.movil.core.horaCorta
import com.agrosoft.movil.domain.Actividad
import com.agrosoft.movil.ui.components.Aviso
import com.agrosoft.movil.ui.components.DialogoApp
import com.agrosoft.movil.ui.components.DialogoConfirmacion
import com.agrosoft.movil.ui.components.EtiquetaEstado
import com.agrosoft.movil.ui.components.FilaDato
import com.agrosoft.movil.ui.components.iconoActividad
import com.agrosoft.movil.ui.theme.Colores

data class TipoActividad(val valor: String, val etiqueta: String)

val tiposActividad = listOf(
    TipoActividad("siembra", "Siembra"),
    TipoActividad("riego", "Riego"),
    TipoActividad("fertilizacion", "Fertilización"),
    TipoActividad("aplicacion", "Aplicación"),
    TipoActividad("poda", "Poda"),
    TipoActividad("monitoreo", "Monitoreo"),
    TipoActividad("cosecha", "Cosecha"),
    TipoActividad("otro", "Otra")
)

data class CamposActividad(
    val etiqueta1: String,
    val clave1: String,
    val etiqueta2: String?,
    val clave2: String?
)

fun camposDe(tipo: String): CamposActividad = when (tipo) {
    "siembra" -> CamposActividad("Variedad o semilla", "variedad", "Cantidad sembrada", "cantidad")
    "riego" -> CamposActividad("Método de riego", "metodo", null, null)
    "fertilizacion" -> CamposActividad("Producto", "producto", "Dosis", "dosis")
    "aplicacion" -> CamposActividad("Producto aplicado", "producto", "Motivo", "motivo")
    "poda" -> CamposActividad("Tipo de poda", "tipo_poda", "Herramienta", "herramienta")
    "monitoreo" -> CamposActividad("Que observaste", "observacion", "Nivel de riesgo", "riesgo")
    "cosecha" -> CamposActividad("Cantidad cosechada", "cantidad", "Unidad", "unidad")
    else -> CamposActividad("Detalle 1", "detalle_1", "Detalle 2", "detalle_2")
}

fun sugerenciaTitulo(tipo: String): String = when (tipo) {
    "siembra" -> "Siembra en el cultivo"
    "riego" -> "Riego del cultivo"
    "fertilizacion" -> "Fertilización del cultivo"
    "aplicacion" -> "Aplicación de producto"
    "poda" -> "Poda del cultivo"
    "monitoreo" -> "Monitoreo del cultivo"
    "cosecha" -> "Cosecha del cultivo"
    else -> "Actividad en el cultivo"
}

fun colorTipo(tipo: String): Color = when (tipo) {
    "siembra" -> Colores.Verde
    "riego" -> Colores.Azul
    "fertilizacion" -> Colores.Menta
    "aplicacion" -> Color(0xFFC4B5FD)
    "poda" -> Color(0xFFF0ABFC)
    "monitoreo" -> Colores.Advertencia
    "cosecha" -> Color(0xFFFDBA74)
    else -> Colores.TextoSecundario
}

@Composable
fun FilaActividad(
    actividad: Actividad,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Colores.Superficie)
            .border(1.dp, Colores.Borde, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (actividad.fotoMostrar != null) {
            AsyncImage(
                model = actividad.fotoMostrar,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Colores.SuperficieAlta),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    iconoActividad(actividad.tipo),
                    contentDescription = null,
                    tint = colorTipo(actividad.tipo),
                    modifier = Modifier.size(24.dp)
                )
            }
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
            if (actividad.descripcion.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    actividad.descripcion,
                    color = Colores.TextoSecundario,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            EtiquetaEstado(actividad.tipoLegible, colorTipo(actividad.tipo))
            if (actividad.pendienteSync) {
                Spacer(Modifier.height(4.dp))
                EtiquetaEstado("Guardado", Colores.Advertencia)
            }
        }
    }
}

@Composable
fun DialogoDetalleActividad(
    actividad: Actividad,
    onCerrar: () -> Unit,
    onEliminar: () -> Unit
) {
    var confirmar by remember { mutableStateOf(false) }

    DialogoApp(titulo = actividad.titulo, onCerrar = onCerrar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                    tint = colorTipo(actividad.tipo),
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    actividad.tipoLegible,
                    color = colorTipo(actividad.tipo),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    actividad.estado.replaceFirstChar { it.uppercase() },
                    color = Colores.TextoSecundario,
                    fontSize = 13.sp
                )
            }
        }

        if (actividad.fotoMostrar != null) {
            AsyncImage(
                model = actividad.fotoMostrar,
                contentDescription = "Evidencia de la actividad",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
        }

        FilaDato(
            "Fecha",
            fechaLarga(actividad.fechaProgramada ?: actividad.fechaCreacion.take(10)) +
                (" " + horaCorta(actividad.fechaCreacion)).trimEnd(),
            Icons.Rounded.CalendarMonth
        )
        FilaDato("Responsable", actividad.responsable.ifBlank { "Sin responsable" }, Icons.Rounded.Person)
        FilaDato("Cultivo", actividad.cultivoNombre ?: "Sin cultivo", Icons.Rounded.Agriculture)

        actividad.detalles.forEach { (clave, valor) ->
            FilaDato(
                clave.replace("_", " ").replaceFirstChar { it.uppercase() },
                valor
            )
        }

        if (actividad.descripcion.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text("Descripción", color = Colores.TextoSecundario, fontSize = 13.sp)
            Text(
                actividad.descripcion,
                color = Colores.Texto,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        if (actividad.evidencias.size > 1) {
            Spacer(Modifier.height(4.dp))
            Text("Evidencias", color = Colores.TextoSecundario, fontSize = 13.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(actividad.evidencias.size) { indice ->
                    val evidencia = actividad.evidencias[indice]
                    AsyncImage(
                        model = evidencia.url,
                        contentDescription = evidencia.descripcion,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }
        }

        if (actividad.pendienteSync) {
            Aviso(
                texto = actividad.ultimoError?.takeIf { it.isNotBlank() }
                    ?: "Este registro está guardado en el teléfono y se enviará cuando haya internet.",
                color = Colores.Advertencia
            )
        }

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
                "Eliminar actividad",
                color = Colores.Error,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }

    if (confirmar) {
        DialogoConfirmacion(
            titulo = "Eliminar actividad",
            mensaje = "Se eliminará \"${actividad.titulo}\" del teléfono y del servidor.",
            onConfirmar = {
                confirmar = false
                onEliminar()
            },
            onCerrar = { confirmar = false }
        )
    }
}
