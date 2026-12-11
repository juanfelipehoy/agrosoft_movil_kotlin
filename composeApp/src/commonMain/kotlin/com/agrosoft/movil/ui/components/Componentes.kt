package com.agrosoft.movil.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.agrosoft.movil.core.fechaLarga
import com.agrosoft.movil.core.isoAMillis
import com.agrosoft.movil.core.millisAIso
import com.agrosoft.movil.ui.theme.Colores
import kotlinx.datetime.Clock

private val colorSobreVerde = Color(0xFF04140B)

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    cargando: Boolean = false,
    habilitado: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = habilitado && !cargando,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Colores.Verde,
            contentColor = colorSobreVerde,
            disabledContainerColor = Colores.VerdeOscuro,
            disabledContentColor = Colores.Menta
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = colorSobreVerde
            )
            Spacer(Modifier.width(12.dp))
            Text("Un momento", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        } else {
            if (icono != null) {
                Icon(icono, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    habilitado: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.heightIn(min = 54.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Colores.Borde),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Colores.Texto)
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun BotonPeligro(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    cargando: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = !cargando,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Colores.Error,
            contentColor = Color.White,
            disabledContainerColor = Colores.Error.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.7f)
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.5.dp,
                color = Color.White
            )
        } else {
            if (icono != null) {
                Icon(icono, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(texto, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun DialogoConfirmacion(
    titulo: String,
    mensaje: String,
    onConfirmar: () -> Unit,
    onCerrar: () -> Unit,
    textoConfirmar: String = "Eliminar"
) {
    DialogoApp(titulo = titulo, onCerrar = onCerrar) {
        Text(
            mensaje,
            color = Colores.TextoSecundario,
            style = MaterialTheme.typography.bodyLarge
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BotonSecundario(
                texto = "Cancelar",
                onClick = onCerrar,
                modifier = Modifier.weight(1f)
            )
            BotonPeligro(
                texto = textoConfirmar,
                onClick = onConfirmar,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    color: Color = Colores.Superficie,
    borde: Color = Colores.Borde,
    contenido: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(color)
            .border(1.dp, borde, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        contenido()
    }
}

@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    marcador: String = "",
    soporte: String? = null,
    error: String? = null,
    lineasMaximas: Int = 1,
    soloLectura: Boolean = false,
    transformacion: VisualTransformation = VisualTransformation.None,
    teclado: KeyboardOptions = KeyboardOptions.Default,
    iconoFinal: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta, fontSize = 15.sp) },
        placeholder = if (marcador.isNotBlank()) {
            { Text(marcador, color = Colores.TextoTenue, fontSize = 16.sp) }
        } else null,
        supportingText = {
            val texto = error ?: soporte
            if (!texto.isNullOrBlank()) {
                Text(
                    texto,
                    color = if (error != null) Colores.Error else Colores.TextoTenue,
                    fontSize = 13.sp
                )
            }
        },
        isError = error != null,
        readOnly = soloLectura,
        minLines = 1,
        maxLines = lineasMaximas,
        singleLine = lineasMaximas == 1,
        visualTransformation = transformacion,
        keyboardOptions = teclado,
        trailingIcon = iconoFinal,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Colores.Verde,
            unfocusedBorderColor = Colores.Borde,
            focusedLabelColor = Colores.Verde,
            unfocusedLabelColor = Colores.TextoSecundario,
            cursorColor = Colores.Verde,
            focusedContainerColor = Colores.Superficie,
            unfocusedContainerColor = Colores.Superficie
        )
    )
}

@Composable
fun Chip(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null
) {
    val fondo = if (seleccionado) Colores.Verde else Colores.SuperficieAlta
    val textoColor = if (seleccionado) colorSobreVerde else Colores.TextoSecundario
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(fondo)
            .border(1.dp, if (seleccionado) Colores.Verde else Colores.Borde, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = textoColor, modifier = Modifier.size(17.dp))
        }
        Text(
            texto,
            color = textoColor,
            fontSize = 14.sp,
            fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun EtiquetaEstado(texto: String, color: Color = Colores.Verde) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(texto, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun Encabezado(
    titulo: String,
    subtitulo: String? = null,
    accion: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = Colores.Texto
            )
            if (!subtitulo.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    subtitulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Colores.TextoSecundario
                )
            }
        }
        if (accion != null) accion()
    }
}

@Composable
fun EstadoVacio(
    icono: ImageVector,
    titulo: String,
    mensaje: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Colores.SuperficieAlta),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = Colores.Verde, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            titulo,
            style = MaterialTheme.typography.titleLarge,
            color = Colores.Texto,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = Colores.TextoSecundario,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun Aviso(
    texto: String,
    color: Color = Colores.Advertencia,
    icono: ImageVector = Icons.Rounded.Warning
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            texto,
            color = color,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun InicialAvatar(nombre: String, tamano: Int = 44, colorFondo: Color = Colores.VerdeOscuro) {
    val iniciales = nombre.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "A" }
    Box(
        modifier = Modifier
            .size(tamano.dp)
            .clip(CircleShape)
            .background(colorFondo)
            .border(1.dp, Colores.Verde.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            iniciales,
            color = Colores.Menta,
            fontSize = (tamano * 0.36f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FilaDato(
    etiqueta: String,
    valor: String,
    icono: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = Colores.TextoSecundario, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            etiqueta,
            color = Colores.TextoSecundario,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            valor,
            color = Colores.Texto,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
fun SeparadorSuave(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Colores.Borde)
    )
}

data class Opcion(val valor: String, val etiqueta: String)

@Composable
fun SelectorOpcion(
    etiqueta: String,
    valor: String,
    opciones: List<Opcion>,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    marcador: String = "Seleccionar"
) {
    var abierto by remember { mutableStateOf(false) }
    val seleccionada = opciones.firstOrNull { it.valor == valor }

    Box(modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { abierto = true },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Colores.Borde),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Colores.Texto)
        ) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(etiqueta, color = Colores.TextoSecundario, fontSize = 12.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    seleccionada?.etiqueta ?: marcador,
                    color = if (seleccionada == null) Colores.TextoTenue else Colores.Texto,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        DropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false },
            modifier = Modifier.background(Colores.SuperficieAlta)
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = {
                        Text(
                            opcion.etiqueta,
                            color = if (opcion.valor == valor) Colores.Verde else Colores.Texto
                        )
                    },
                    onClick = {
                        onCambio(opcion.valor)
                        abierto = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorFecha(
    etiqueta: String,
    valorIso: String?,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var abierto by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { abierto = true },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Colores.Borde),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Colores.Texto)
    ) {
        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Colores.Verde)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
            Text(etiqueta, color = Colores.TextoSecundario, fontSize = 12.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                if (valorIso.isNullOrBlank()) "Seleccionar fecha" else fechaLarga(valorIso)
                    .replaceFirstChar { it.uppercase() },
                color = if (valorIso.isNullOrBlank()) Colores.TextoTenue else Colores.Texto,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (abierto) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = isoAMillis(valorIso)
                ?: Clock.System.now().toEpochMilliseconds()
        )
        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { onCambio(millisAIso(it)) }
                    abierto = false
                }) {
                    Text("Listo", color = Colores.Verde, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { abierto = false }) {
                    Text("Cancelar", color = Colores.TextoSecundario)
                }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}


@Composable
fun DialogoApp(
    titulo: String,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier,
    encabezadoExtra: (@Composable () -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onCerrar) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(max = 700.dp),
            shape = RoundedCornerShape(26.dp),
            color = Colores.SuperficieAlta
        ) {
            Column(Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        titulo,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Colores.Texto,
                        modifier = Modifier.weight(1f)
                    )
                    if (encabezadoExtra != null) {
                        encabezadoExtra()
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = onCerrar) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Cerrar",
                            tint = Colores.TextoSecundario
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = contenido
                )
            }
        }
    }
}
