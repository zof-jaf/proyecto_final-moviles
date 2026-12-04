package com.example.holocron.data.model

/**
 * Modelo de dominio del detalle de un personaje.
 * alturaCm y masaKg son nulos porque SWAPI envía "unknown" / "n/a".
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
