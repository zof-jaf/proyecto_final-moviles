package com.example.holocron.data.model

/**
 * Modelo de dominio de una película, ya ordenable por episodio.
 */
data class Pelicula(
    val id: Int,
    val episodio: Int,
    val titulo: String,
    val director: String,
    val fechaEstreno: String
)
