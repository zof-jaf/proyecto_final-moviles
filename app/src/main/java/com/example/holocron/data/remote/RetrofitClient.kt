package com.example.holocron.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Única instancia de Retrofit para toda la app (singleton).
 *
 * La BASE_URL termina en "/", como exige SWAPI. Gracias a que aquí se define,
 * cambiar de API (por ejemplo al espejo https://swapi.py4e.com/api/) solo requiere
 * editar esta línea.
 */
object RetrofitClient {
    private const val BASE_URL = "https://swapi.dev/api/"

    val api: StarWarsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StarWarsApiService::class.java)
    }
}
