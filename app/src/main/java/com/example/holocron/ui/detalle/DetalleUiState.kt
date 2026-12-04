package com.example.holocron.ui.detalle

import com.example.holocron.data.model.DetallePersonaje

/**
 * Estado de la pantalla de detalle de personaje.
 *
 * Loading / Success(detalle) / Error. Solo tres estados mutuamente excluyentes
 * gracias a la sealed interface.
 */
sealed interface DetalleUiState {
    object Loading : DetalleUiState
    data class Success(val detalle: DetallePersonaje) : DetalleUiState
    data class Error(val mensaje: String) : DetalleUiState
}
