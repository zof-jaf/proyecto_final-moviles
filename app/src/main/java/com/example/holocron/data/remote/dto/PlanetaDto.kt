package com.example.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Reflejo exacto del JSON de SWAPI para un planeta.
 */
data class PlanetaDto(
    val name: String,
    @SerializedName("climate") val climate: String?,
    @SerializedName("population") val population: String?,
    val url: String
)
