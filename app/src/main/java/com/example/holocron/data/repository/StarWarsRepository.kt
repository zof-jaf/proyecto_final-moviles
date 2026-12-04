package com.example.holocron.data.repository

import android.util.Log
import com.example.holocron.data.mapper.aDoubleONull
import com.example.holocron.data.mapper.aTextoONull
import com.example.holocron.data.mapper.idDesdeUrl
import com.example.holocron.data.mapper.toDetalle
import com.example.holocron.data.mapper.toPaginaPersonajes
import com.example.holocron.data.mapper.toPelicula
import com.example.holocron.data.remote.StarWarsApiService
import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.data.model.PaginaPersonajes
import com.example.holocron.data.model.Pelicula
import com.example.holocron.data.model.Personaje
import kotlin.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/**
 * Única puerta de entrada a los datos. Toda llamada a la red pasa por aquí.
 *
 * Todas las funciones públicas son suspend y devuelven Result<T>: nunca lanzan
 * excepciones hacia el ViewModel. Captura IOException (sin internet), HttpException
 * (404, 5xx) y las traduce a Result.failure.
 *
 * Combina peticiones en paralelo con coroutineScope { async { } ... awaitAll() }
 * para el detalle del personaje (planeta + películas).
 */
class StarWarsRepository(private val api: StarWarsApiService) {

    private val TAG = "Holocron"

    /**
     * Auxiliar que envuelve una llamada suspend en Result, relanzando siempre
     * CancellationException (nunca se muestra como error al usuario).
     */
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    /**
     * Lista paginada de personajes (página n). Devuelve personajes + hayMas.
     */
    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d(TAG, "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    /**
     * Búsqueda de personajes por nombre en el servidor.
     */
    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d(TAG, "GET people/?search=$texto")
        api.buscarPersonajes(texto.trim()).toPaginaPersonajes().personajes
    }

    /**
     * Detalle de un personaje: obtiene el personaje y, EN PARALELO, su planeta natal
     * y todas sus películas (una petición por película). Todas dentro de un
     * coroutineScope para concurrencia estructurada: si una falla, se cancelan las demás.
     */
    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        val dto = api.getPersonaje(id)

        coroutineScope {
            val planeta = async { api.getPlaneta(dto.homeworld.idDesdeUrl()) }
            val peliculas = dto.films.map { url ->
                async { api.getPelicula(url.idDesdeUrl()) }
            }

            val detalle = dto.toDetalle(
                planeta = planeta.await().name.aTextoONull() ?: "Desconocido",
                peliculas = peliculas.awaitAll().map { it.title }
            )

            Log.d(TAG, "Detalle $id en ${System.currentTimeMillis() - inicio} ms")
            detalle
        }
    }

    /**
     * Lista de películas ordenadas por número de episodio (el repositorio se encarga,
     * ni el ViewModel ni el Composable reordenan).
     */
    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d(TAG, "GET films/")
        api.getPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }

}
