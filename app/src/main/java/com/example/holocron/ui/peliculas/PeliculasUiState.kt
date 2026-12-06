package com.example.holocron.ui.peliculas

import com.example.holocron.data.model.Pelicula

/**
 * Estados posibles de la lista de películas.
 */
sealed interface PeliculasUiState {
    data object Loading : PeliculasUiState
    data class Success(val peliculas: List<Pelicula>) : PeliculasUiState
    data class Error(val mensaje: String) : PeliculasUiState
}
