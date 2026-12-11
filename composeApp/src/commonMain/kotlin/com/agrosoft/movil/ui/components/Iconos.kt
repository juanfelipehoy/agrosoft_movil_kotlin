package com.agrosoft.movil.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Compost
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

fun iconoActividad(tipo: String): ImageVector = when (tipo.lowercase()) {
    "siembra" -> Icons.Rounded.Spa
    "riego" -> Icons.Rounded.WaterDrop
    "fertilizacion" -> Icons.Rounded.Compost
    "aplicacion" -> Icons.Rounded.Science
    "poda" -> Icons.Rounded.ContentCut
    "monitoreo" -> Icons.Rounded.Visibility
    "cosecha" -> Icons.Rounded.Agriculture
    else -> Icons.Rounded.EditNote
}
