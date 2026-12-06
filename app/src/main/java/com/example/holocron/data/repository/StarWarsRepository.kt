package com.example.holocron.data.repository

import android.util.Log
import com.example.holocron.data.mapper.idDesdeUrl
import com.example.holocron.data.mapper.toDetalle
import com.example.holocron.data.mapper.toPaginaPersonajes
import com.example.holocron.data.mapper.toPelicula
import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.data.model.PaginaPersonajes
import com.example.holocron.data.model.Pelicula
import com.example.holocron.data.model.Personaje
import com.example.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/**
 * Fuente de datos de la aplicación. Todas las peticiones de red pasan por aquí
 * y se devuelven como [Result] para que los ViewModels no tengan que manejar
 * excepciones de Retrofit.
 */
class StarWarsRepository(private val api: StarWarsApiService) {

    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        api.buscarPersonajes(texto.trim()).toPaginaPersonajes().personajes
    }

    /**
     * Carga el personaje, su planeta natal y sus películas. El planeta y las
     * películas se solicitan en paralelo dentro de un [coroutineScope].
     */
    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        val personaje = api.getPersonaje(id)

        val detalle = coroutineScope {
            val planeta = async { api.getPlaneta(personaje.homeworld.idDesdeUrl()) }
            val peliculas = personaje.films.map { url ->
                async { api.getPelicula(url.idDesdeUrl()) }
            }

            personaje.toDetalle(
                planeta = planeta.await().name.ifBlank { "Desconocido" },
                peliculas = peliculas.awaitAll().map { it.title }
            )
        }

        Log.d(TAG, "Detalle de $id cargado en ${System.currentTimeMillis() - inicio} ms")
        detalle
    }

    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        api.getPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Error al consultar la API", e)
        Result.failure(e)
    }

    private companion object {
        const val TAG = "Holocron"
    }
}
