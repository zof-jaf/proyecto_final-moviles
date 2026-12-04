package com.example.holocron.ui.peliculas

import com.example.holocron.data.model.Pelicula

/**
 * Estado de la pantalla de películas.
 * El orden por episodio lo garantiza el Repository; ni el ViewModel ni el Composable reordenan.
 */
sealed interface PeliculasUiState {
    object Loading : PeliculasUiState
    data class Success(val peliculas: List<Pelicula>) : PeliculasUiState
    data class Error(val mensaje: String) : PeliculasUiState
}
