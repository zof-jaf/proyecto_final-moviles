package com.example.holocron.data.model

/**
 * Página de personajes y si existe una página siguiente.
 */
data class PaginaPersonajes(
    val personajes: List<Personaje>,
    val hayMas: Boolean
)
