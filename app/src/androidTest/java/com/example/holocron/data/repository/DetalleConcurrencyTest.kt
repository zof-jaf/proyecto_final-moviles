package com.example.holocron.data.repository

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.holocron.data.mapper.idDesdeUrl
import com.example.holocron.data.remote.RetrofitClient
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DetalleConcurrencyTest {

    @Test
    fun compareSequentialAndParallelDetailRequests() {
        runBlocking {
            val api = RetrofitClient.api
            val repository = StarWarsRepository(api)
            val sequentialTimes = mutableListOf<Long>()
            val parallelTimes = mutableListOf<Long>()

            repeat(3) { attempt ->
                val sequentialStart = System.nanoTime()
                val person = api.getPersonaje(1)
                api.getPlaneta(person.homeworld.idDesdeUrl())
                person.films.forEach { filmUrl ->
                    api.getPelicula(filmUrl.idDesdeUrl())
                }
                sequentialTimes += (System.nanoTime() - sequentialStart) / 1_000_000

                val parallelStart = System.nanoTime()
                repository.obtenerDetalle(1).getOrThrow()
                parallelTimes += (System.nanoTime() - parallelStart) / 1_000_000

                Log.i(
                    "E6",
                    "Intento ${attempt + 1}: secuencial=${sequentialTimes.last()} ms, " +
                        "paralelo=${parallelTimes.last()} ms"
                )
            }
            Log.i(
                "E6",
                "Promedios: secuencial=${sequentialTimes.average().toLong()} ms, " +
                    "paralelo=${parallelTimes.average().toLong()} ms"
            )
        }
    }
}
