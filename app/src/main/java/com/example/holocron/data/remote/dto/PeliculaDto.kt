package com.example.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Reflejo exacto del JSON de SWAPI para una película.
 * episode_id y release_date llevan guion bajo en el JSON: requieren @SerializedName.
 * episode_id llega como número (Int), no como texto.
 */
data class PeliculaDto(
    val title: String,
    @SerializedName("episode_id") val episodeId: Int,
    val director: String,
    @SerializedName("release_date") val releaseDate: String,
    val url: String
)
