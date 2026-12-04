package com.example.holocron.data.remote.dto

/**
 * Estructura común de todas las respuestas de lista de SWAPI:
 * { count, next, previous, results }
 */
data class PageDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
