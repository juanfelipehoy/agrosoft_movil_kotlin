package com.agrosoft.movil.data.settings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import platform.Foundation.NSUserDefaults

class AlmacenPreferenciasIOS : AlmacenPreferencias {

    private val defaults = NSUserDefaults.standardUserDefaults
    private val flujo = MutableStateFlow(leerTodo())

    override fun observar(): Flow<Map<String, String>> = flujo

    override suspend fun guardar(valores: Map<String, String>) {
        valores.forEach { (clave, valor) -> defaults.setObject(valor, forKey = clave) }
        defaults.synchronize()
        flujo.value = leerTodo()
    }

    override suspend fun eliminar(claves: Set<String>) {
        claves.forEach { clave -> defaults.removeObjectForKey(clave) }
        defaults.synchronize()
        flujo.value = leerTodo()
    }

    private fun leerTodo(): Map<String, String> {
        val resultado = mutableMapOf<String, String>()
        defaults.dictionaryRepresentation().forEach { (clave, valor) ->
            if (clave is String && valor is String) {
                resultado[clave] = valor
            }
        }
        return resultado
    }
}
