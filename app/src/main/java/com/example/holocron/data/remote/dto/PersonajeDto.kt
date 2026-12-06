package com.example.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de SWAPI para un personaje. Los valores numéricos llegan como
 * texto y el id no viene incluido: se obtiene de la url.
 */
data class PersonajeDto(
    val name: String,
    val height: String,
    val mass: String,
    @SerializedName("birth_year") val birthYear: String,
    val gender: String,
    val homeworld: String,
    val films: List<String>,
    val url: String
)
