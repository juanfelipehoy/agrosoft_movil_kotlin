package com.agrosoft.movil.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Colores {
    val Fondo = Color(0xFF07120E)
    val FondoSecundario = Color(0xFF0C1A14)
    val Superficie = Color(0xFF10221B)
    val SuperficieAlta = Color(0xFF172D24)
    val Borde = Color(0xFF244033)
    val Verde = Color(0xFF4ADE80)
    val VerdeFuerte = Color(0xFF22C55E)
    val VerdeOscuro = Color(0xFF14532D)
    val Menta = Color(0xFFA7F3D0)
    val Texto = Color(0xFFF3F8F5)
    val TextoSecundario = Color(0xFFA3B8AC)
    val TextoTenue = Color(0xFF6F8779)
    val Advertencia = Color(0xFFFBBF24)
    val Error = Color(0xFFFF8A80)
    val Azul = Color(0xFF7DD3FC)
}

private val esquema = darkColorScheme(
    primary = Colores.Verde,
    onPrimary = Color(0xFF04140B),
    primaryContainer = Colores.VerdeOscuro,
    onPrimaryContainer = Colores.Menta,
    secondary = Colores.Menta,
    onSecondary = Color(0xFF04140B),
    secondaryContainer = Colores.SuperficieAlta,
    onSecondaryContainer = Colores.Texto,
    tertiary = Colores.Azul,
    background = Colores.Fondo,
    onBackground = Colores.Texto,
    surface = Colores.Superficie,
    onSurface = Colores.Texto,
    surfaceVariant = Colores.SuperficieAlta,
    onSurfaceVariant = Colores.TextoSecundario,
    outline = Colores.Borde,
    outlineVariant = Colores.Borde,
    error = Colores.Error,
    onError = Color(0xFF2A0A08)
)

private val tipografia = Typography(
    displaySmall = TextStyle(
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 17.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp
    )
)

private val formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AgroSoftTema(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = esquema,
        typography = tipografia,
        shapes = formas,
        content = contenido
    )
}
