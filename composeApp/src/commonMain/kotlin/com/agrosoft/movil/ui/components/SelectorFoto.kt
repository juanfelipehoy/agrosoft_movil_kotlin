package com.agrosoft.movil.ui.components

import androidx.compose.runtime.Composable

/** Acciones para elegir una foto: desde la galería o tomando una nueva con la cámara. */
class SelectorFotos(
    val desdeGaleria: () -> Unit,
    val desdeCamara: () -> Unit
)

/**
 * Devuelve las acciones que abren la galería y la cámara del dispositivo.
 * La foto se entrega como bytes listos para guardar o enviar.
 */
@Composable
expect fun recordarSelectorFotos(onFoto: (ByteArray) -> Unit): SelectorFotos
