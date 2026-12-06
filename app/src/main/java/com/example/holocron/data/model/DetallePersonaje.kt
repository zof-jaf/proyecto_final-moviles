package com.example.holocron.data.model

/**
 * Datos completos de un personaje para la pantalla de detalle.
 * Los valores desconocidos se normalizan durante el mapeo.
 */
data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String,
    val genero: String,
    val planetaNatal: String,
    val peliculas: List<String>
)
