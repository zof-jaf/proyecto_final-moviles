package com.example.holocron

import android.app.Application
import com.example.holocron.di.AppContainer

/**
 * Punto de arranque de la aplicación. Crea una sola instancia de [AppContainer]
 * y la comparte con los ViewModels.
 */
class HolocronApp : Application() {
    val container = AppContainer()
}
