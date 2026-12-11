package com.agrosoft.movil.core

import kotlin.random.Random

/** Genera un identificador unico (UUID v4) sin depender de la plataforma. */
fun nuevoUuid(): String {
    val bytes = ByteArray(16).also { Random.Default.nextBytes(it) }
    bytes[6] = ((bytes[6].toInt() and 0x0F) or 0x40).toByte()
    bytes[8] = ((bytes[8].toInt() and 0x3F) or 0x80).toByte()
    val hex = bytes.joinToString("") { b ->
        val v = b.toInt() and 0xFF
        v.toString(16).padStart(2, '0')
    }
    return "${hex.substring(0, 8)}-${hex.substring(8, 12)}-${hex.substring(12, 16)}-" +
        "${hex.substring(16, 20)}-${hex.substring(20, 32)}"
}
