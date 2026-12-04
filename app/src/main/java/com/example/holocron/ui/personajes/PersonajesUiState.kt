package com.example.holocron.ui.personajes

import com.example.holocron.data.model.Personaje

/**
 * Estado de la pantalla de lista de personajes.
 *
 * Se usa sealed interface para que el compilador obligue a manejar TODOS los estados
 * y no existan "estados imposibles" (p. ej. isLoading=true y hasError=true al mismo tiempo).
 *
 * Estados posibles:
 * - Loading: carga inicial
 * - Success: tiene personajes, hayMas (paginación), cargandoMas y errorPaginacion opcional
 * - Empty: búsqueda sin resultados (consulta guardada para mostrarla)
 * - Error: fallo de red con mensaje amable
 */
sealed interface PersonajesUiState {
    object Loading : PersonajesUiState

    data class Success(
        val personajes: List<Personaje>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null
    ) : PersonajesUiState

    data class Empty(val consulta: String) : PersonajesUiState

    data class Error(val mensaje: String) : PersonajesUiState
}
