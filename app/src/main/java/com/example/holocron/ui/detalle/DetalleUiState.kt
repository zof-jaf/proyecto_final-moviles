package com.example.holocron.ui.detalle

import com.example.holocron.data.model.DetallePersonaje

/**
 * Estados posibles de la pantalla de detalle.
 */
sealed interface DetalleUiState {
    data object Loading : DetalleUiState
    data class Success(val detalle: DetallePersonaje) : DetalleUiState
    data class Error(val mensaje: String) : DetalleUiState
}
