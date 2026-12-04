package com.example.holocron.data.model

/**
 * Modelo de dominio limpio y tipado que usa la app. No depende de Retrofit ni Gson.
 */
data class Personaje(
    val id: Int,
    val nombre: String,
    val genero: String
)
