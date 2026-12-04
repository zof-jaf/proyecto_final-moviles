package com.example.holocron.data.mapper

import com.example.holocron.data.remote.dto.PageDto
import com.example.holocron.data.remote.dto.PeliculaDto
import com.example.holocron.data.remote.dto.PersonajeDto
import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.data.model.PaginaPersonajes
import com.example.holocron.data.model.Pelicula
import com.example.holocron.data.model.Personaje

/**
 * Extrae el id numérico de una URL de SWAPI.
 * Ejemplo: "https://swapi.dev/api/people/1/" -> 1
 */
fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

/**
 * Convierte un número "sucio" de SWAPI a Double?.
 * Quita la coma de miles ("1,358" -> 1358.0) y devuelve null para "unknown" / "n/a".
 */
fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

/**
 * Limpieza de "unknown" / "n/a" a null para textos que representan cantidades.
 */
fun String.aTextoONull(): String? = when (trim().lowercase()) {
    "unknown", "n/a", "" -> null
    else -> this
}

/**
 * Convierte PersonajeDto -> Personaje (modelo de dominio). Extrae el id de la url.
 */
fun PersonajeDto.toPersonaje(): Personaje =
    Personaje(
        id = url.idDesdeUrl(),
        nombre = name,
        genero = gender
    )

/**
 * Convierte PageDto<PersonajeDto> -> PaginaPersonajes.
 * hayMas = next != null (página inexistente devuelve 404, por eso no se pide más cuando next es null).
 */
fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes =
    PaginaPersonajes(
        personajes = results.map { it.toPersonaje() },
        hayMas = next != null
    )

/**
 * Convierte PersonajeDto + planeta + títulos de películas -> DetallePersonaje.
 * La limpieza de altura/masa ocurre aquí, en el mapper (nunca en el Composable).
 */
fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje =
    DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = height.aTextoONull()?.toIntOrNull(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear,
        genero = gender,
        planetaNatal = planeta,
        peliculas = peliculas
    )

/**
 * Convierte PeliculaDto -> Pelicula (modelo de dominio). Extrae el id de la url.
 */
fun PeliculaDto.toPelicula(): Pelicula =
    Pelicula(
        id = url.idDesdeUrl(),
        episodio = episodeId,
        titulo = title,
        director = director,
        fechaEstreno = releaseDate
    )
