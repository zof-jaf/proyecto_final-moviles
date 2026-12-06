package com.example.holocron.di

import com.example.holocron.data.remote.RetrofitClient
import com.example.holocron.data.repository.StarWarsRepository

/**
 * Contenedor de dependencias de la aplicación.
 *
 * Mantiene una única instancia del repositorio para que todas las pantallas
 * compartan la misma configuración de red.
 */
class AppContainer {
    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}
