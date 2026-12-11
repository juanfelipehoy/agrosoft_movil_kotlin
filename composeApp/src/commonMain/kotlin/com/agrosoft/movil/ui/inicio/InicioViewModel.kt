package com.agrosoft.movil.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agrosoft.movil.data.repository.ActividadRepository
import com.agrosoft.movil.data.repository.AuthRepository
import com.agrosoft.movil.data.repository.CultivoRepository
import com.agrosoft.movil.domain.Actividad
import com.agrosoft.movil.domain.Cultivo
import com.agrosoft.movil.domain.Resumen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InicioViewModel(
    private val actividades: ActividadRepository,
    cultivos: CultivoRepository,
    auth: AuthRepository
) : ViewModel() {

    val resumen: StateFlow<Resumen> = actividades.resumen
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Resumen())

    val recientes: StateFlow<List<Actividad>> = actividades.recientes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cultivos: StateFlow<List<Cultivo>> = cultivos.cultivos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val usuario = auth.usuario
    val ultimaSync = auth.ultimaSync

    fun sincronizar() {
        viewModelScope.launch { actividades.sincronizar() }
    }
}
