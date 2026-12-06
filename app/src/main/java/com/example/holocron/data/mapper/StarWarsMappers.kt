package com.example.holocron.data.mapper

import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.data.model.PaginaPersonajes
import com.example.holocron.data.model.Pelicula
import com.example.holocron.data.model.Personaje
import com.example.holocron.data.remote.dto.PageDto
import com.example.holocron.data.remote.dto.PeliculaDto
import com.example.holocron.data.remote.dto.PersonajeDto

private const val DESCONOCIDO = "Desconocido"

/**
 * Extrae el id numérico de una URL de SWAPI:
 * "https://swapi.dev/api/people/1/" -> 1
 */
fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

/**
 * Convierte un número enviado como texto por SWAPI. Quita el separador de miles
 * y devuelve null cuando el valor no es numérico ("unknown", "n/a").
 */
fun String.aDoubleONull(): Double? = trim().replace(",", "").toDoubleOrNull()

/**
 * Normaliza textos que SWAPI usa para indicar ausencia de dato.
 */
fun String.aTextoONull(): String? {
    val texto = trim()
    return texto.takeUnless {
        it.isEmpty() || it.equals("unknown", ignoreCase = true) || it.equals("n/a", ignoreCase = true)
    }
}

/**
 * Traduce los valores de género de SWAPI a etiquetas en español.
 */
fun String.aGeneroLegible(): String = when (trim().lowercase()) {
    "male" -> "Masculino"
    "female" -> "Femenino"
    "hermaphrodite" -> "Hermafrodita"
    "none" -> "Sin género"
    else -> aTextoONull() ?: DESCONOCIDO
}

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),
    nombre = name,
    genero = gender.aGeneroLegible()
)

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map { it.toPersonaje() },
    hayMas = next != null
)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje = DetallePersonaje(
    id = url.idDesdeUrl(),
    nombre = name,
    alturaCm = height.aTextoONull()?.toIntOrNull(),
    masaKg = mass.aDoubleONull(),
    anioNacimiento = birthYear.aTextoONull() ?: DESCONOCIDO,
    genero = gender.aGeneroLegible(),
    planetaNatal = planeta,
    peliculas = peliculas
)

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)
