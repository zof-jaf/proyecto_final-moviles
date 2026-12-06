package com.example.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de SWAPI para una película.
 */
data class PeliculaDto(
    val title: String,
    @SerializedName("episode_id") val episodeId: Int,
    val director: String,
    @SerializedName("release_date") val releaseDate: String,
    val url: String
)
