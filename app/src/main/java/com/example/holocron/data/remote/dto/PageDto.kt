package com.example.holocron.data.remote.dto

/**
 * Envoltura de las respuestas paginadas de SWAPI.
 */
data class PageDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
