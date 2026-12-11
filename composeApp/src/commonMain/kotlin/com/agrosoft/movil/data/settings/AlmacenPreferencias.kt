package com.agrosoft.movil.data.settings

import kotlinx.coroutines.flow.Flow

/**
 * Almacen simple de clave/valor que se adapta a la plataforma.
 * En Android se respalda en DataStore y en iOS en UserDefaults.
 */
interface AlmacenPreferencias {
    fun observar(): Flow<Map<String, String>>
    suspend fun guardar(valores: Map<String, String>)
    suspend fun eliminar(claves: Set<String>)
}
