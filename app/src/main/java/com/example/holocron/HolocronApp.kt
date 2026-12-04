package com.example.holocron

import android.app.Application
import com.example.holocron.di.AppContainer

/**
 * Clase Application que instancia el [AppContainer] una sola vez.
 *
 * El contenedor es la inyección de dependencias manual del taller: crea RetrofitClient ->
 * StarWarsApiService -> StarWarsRepository y lo comparte con todos los ViewModels.
 */
class HolocronApp : Application() {
    val container = AppContainer()
}
