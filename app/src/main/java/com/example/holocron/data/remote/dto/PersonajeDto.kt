package com.example.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Reflejo exacto del JSON de SWAPI para un personaje.
 * Todos los números se declaran como String porque así llegan ("172", "unknown", "1,358").
 * No contiene el campo id: SWAPI solo envía la url.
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
