package com.example.holocron.di

import com.example.holocron.data.remote.RetrofitClient
import com.example.holocron.data.repository.StarWarsRepository

/**
 * Inyección de dependencias manual.
 *
 * Crea y comparte las dependencias de toda la aplicación:
 * RetrofitClient (una sola instancia) → StarWarsApiService → StarWarsRepository.
 *
 * Gracias a este contenedor, cambiar la API (por ejemplo, al espejo swapi.py4e.com)
 * solo requiere tocar una línea: la BASE_URL de RetrofitClient.
 */
class AppContainer {
    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}
