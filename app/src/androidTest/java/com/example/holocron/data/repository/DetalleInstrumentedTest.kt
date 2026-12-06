package com.example.holocron.data.repository

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.holocron.data.mapper.idDesdeUrl
import com.example.holocron.data.remote.RetrofitClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integración contra SWAPI: verifican el detalle de un personaje
 * y comparan el tiempo de las peticiones secuenciales con las paralelas.
 */
@RunWith(AndroidJUnit4::class)
class DetalleInstrumentedTest {

    private val repository = StarWarsRepository(RetrofitClient.api)

    @Test
    fun elDetalleDeLukeIncluyeSuPlanetaYSusPeliculas() {
        runBlocking {
            val detalle = repository.obtenerDetalle(1).getOrThrow()

            assertEquals("Luke Skywalker", detalle.nombre)
            assertEquals("Tatooine", detalle.planetaNatal)
            assertEquals(4, detalle.peliculas.size)
        }
    }

    @Test
    fun comparaPeticionesSecuencialesYParalelas() {
        runBlocking {
            val api = RetrofitClient.api
            val secuenciales = mutableListOf<Long>()
            val paralelos = mutableListOf<Long>()

            repeat(3) { intento ->
                val inicioSecuencial = System.nanoTime()
                val personaje = api.getPersonaje(1)
                api.getPlaneta(personaje.homeworld.idDesdeUrl())
                personaje.films.forEach { url -> api.getPelicula(url.idDesdeUrl()) }
                secuenciales += (System.nanoTime() - inicioSecuencial) / 1_000_000

                val inicioParalelo = System.nanoTime()
                val detalle = repository.obtenerDetalle(1).getOrThrow()
                paralelos += (System.nanoTime() - inicioParalelo) / 1_000_000

                assertEquals(4, detalle.peliculas.size)
                Log.i(
                    TAG,
                    "Intento ${intento + 1}: secuencial=${secuenciales.last()} ms, " +
                        "paralelo=${paralelos.last()} ms"
                )
            }

            Log.i(
                TAG,
                "Promedios: secuencial=${secuenciales.average().toLong()} ms, " +
                    "paralelo=${paralelos.average().toLong()} ms"
            )
        }
    }

    private companion object {
        const val TAG = "DetalleInstrumentedTest"
    }
}
