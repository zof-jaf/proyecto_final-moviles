package com.example.holocron.ui.personajes

import com.example.holocron.data.model.Personaje

/**
 * Estados posibles de la lista de personajes. La interfaz siempre muestra
 * exactamente uno de ellos.
 */
sealed interface PersonajesUiState {
    data object Loading : PersonajesUiState

    data class Success(
        val personajes: List<Personaje>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null
    ) : PersonajesUiState

    data class Empty(val consulta: String) : PersonajesUiState

    data class Error(val mensaje: String) : PersonajesUiState
}
