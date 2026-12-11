package com.agrosoft.movil.data.photos

import com.agrosoft.movil.core.nuevoUuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
actual class PhotoStore {

    private val carpeta: String by lazy {
        val documentos = NSSearchPathForDirectoriesInDomains(
            NSDocumentDirectory,
            NSUserDomainMask,
            true
        ).firstOrNull() as? String ?: "."
        val ruta = "$documentos/evidencias"
        NSFileManager.defaultManager.createDirectoryAtPath(
            path = ruta,
            withIntermediateDirectories = true,
            attributes = null,
            error = null
        )
        ruta
    }

    actual suspend fun guardar(bytes: ByteArray): String = withContext(Dispatchers.Default) {
        val archivo = "$carpeta/${nuevoUuid()}.jpg"
        bytes.aData().writeToFile(archivo, atomically = true)
        "file://$archivo"
    }

    actual suspend fun leer(ruta: String): ByteArray? = withContext(Dispatchers.Default) {
        val camino = ruta.removePrefix("file://")
        val datos = NSData.dataWithContentsOfFile(camino) ?: return@withContext null
        datos.aBytes()
    }

    actual suspend fun eliminar(ruta: String) {
        withContext(Dispatchers.Default) {
            NSFileManager.defaultManager.removeItemAtPath(ruta.removePrefix("file://"), null)
        }
    }

    private fun ByteArray.aData(): NSData {
        if (isEmpty()) return NSData()
        return usePinned { fijado ->
            NSData.create(bytes = fijado.addressOf(0), length = size.toULong())
        }
    }

    private fun NSData.aBytes(): ByteArray {
        val tamano = length.toInt()
        if (tamano == 0) return ByteArray(0)
        val salida = ByteArray(tamano)
        salida.usePinned { fijado ->
            memcpy(fijado.addressOf(0), bytes, length)
        }
        return salida
    }
}
