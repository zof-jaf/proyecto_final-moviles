package com.example.holocron.data.model

/**
 * Modelo de dominio de una página paginada de personajes.
 * hayMas indica si hay una página siguiente (next != null en la respuesta de SWAPI).
 */
data class PaginaPersonajes(
    val personajes: List<Personaje>,
    val hayMas: Boolean
)
