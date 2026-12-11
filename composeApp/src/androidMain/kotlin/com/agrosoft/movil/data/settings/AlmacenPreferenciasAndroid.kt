package com.agrosoft.movil.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.agrosoftDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "agrosoft_settings"
)

class AlmacenPreferenciasAndroid(private val context: Context) : AlmacenPreferencias {

    override fun observar(): Flow<Map<String, String>> =
        context.agrosoftDataStore.data.map { prefs ->
            prefs.asMap().entries.associate { (clave, valor) ->
                clave.name to valor.toString()
            }
        }

    override suspend fun guardar(valores: Map<String, String>) {
        context.agrosoftDataStore.edit { prefs ->
            valores.forEach { (clave, valor) ->
                prefs[stringPreferencesKey(clave)] = valor
            }
        }
    }

    override suspend fun eliminar(claves: Set<String>) {
        context.agrosoftDataStore.edit { prefs ->
            claves.forEach { clave -> prefs.remove(stringPreferencesKey(clave)) }
        }
    }
}
