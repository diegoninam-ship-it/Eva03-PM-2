package com.tecsup.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class Planeta(
    val nombre: String,
    val descripcion: String
)

data class CorrutinasUiState(
    val planetas: List<Planeta> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String = ""
)

class CorrutinasViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CorrutinasUiState())
    val uiState: StateFlow<CorrutinasUiState> = _uiState

    private val listaPlanetas = listOf(
        Planeta("Mercurio",  "El planeta más cercano al Sol."),
        Planeta("Venus",     "El más caliente del sistema solar."),
        Planeta("Tierra",    "Nuestro hogar, el planeta azul."),
        Planeta("Marte",     "El planeta rojo con el mayor volcán."),
        Planeta("Júpiter",   "El gigante gaseoso más grande."),
        Planeta("Saturno",   "Famoso por sus anillos de hielo."),
        Planeta("Urano",     "Gira sobre su eje de forma lateral."),
        Planeta("Neptuno",   "El más lejano y ventoso del sistema."),
        Planeta("Plutón",    "Planeta enano, antes el noveno."),
        Planeta("Eris",      "El planeta enano más masivo conocido.")
    )

    // ------------------------------------------------------------------
    // SIN CORRUTINA — Thread.sleep() en el Main Thread
    // La UI se congela, el spinner no gira, nada responde
    // ------------------------------------------------------------------
    fun cargarSinCorrutina() {
        _uiState.value = CorrutinasUiState(
            cargando = true,
            mensaje = "Cargando sin corrutina..."
        )

        Thread.sleep(2_500)

        _uiState.value = CorrutinasUiState(
            planetas = listaPlanetas,
            mensaje = "Lista cargada SIN corrutina (UI estuvo congelada)"
        )
    }

    // ------------------------------------------------------------------
    // CON CORRUTINA — viewModelScope + Dispatchers.IO
    // El Main Thread queda libre, el spinner gira, la UI responde
    // Al salir del withContext regresa automáticamente al Main Thread
    // ------------------------------------------------------------------
    fun cargarConCorrutina() {
        viewModelScope.launch {
            _uiState.value = CorrutinasUiState(
                cargando = true,
                mensaje = "Cargando con corrutina..."
            )

            withContext(Dispatchers.IO) {
                delay(2_500)
            }

            _uiState.value = CorrutinasUiState(
                planetas = listaPlanetas,
                mensaje = "Lista cargada CON corrutina (UI estuvo fluida)"
            )
        }
    }

    // ------------------------------------------------------------------
    // LIMPIAR — Resetea el estado
    // viewModelScope cancela cualquier corrutina activa automáticamente
    // ------------------------------------------------------------------
    fun limpiar() {
        _uiState.value = CorrutinasUiState()
    }
}