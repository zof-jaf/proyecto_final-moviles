package com.example.holocron.data.mapper

import com.example.holocron.data.remote.dto.PageDto
import com.example.holocron.data.remote.dto.PersonajeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StarWarsMappersTest {

    @Test
    fun `extrae el id de la url y detecta si hay más páginas`() {
        val pagina = PageDto(
            count = 1,
            next = "https://swapi.dev/api/people/?page=2",
            previous = null,
            results = listOf(personaje(url = "https://swapi.dev/api/people/1/"))
        ).toPaginaPersonajes()

        assertEquals(1, pagina.personajes.single().id)
        assertTrue(pagina.hayMas)
    }

    @Test
    fun `normaliza valores desconocidos y convierte la masa con separador de miles`() {
        val detalle = personaje(height = "unknown", mass = "1,358", birthYear = "unknown")
            .toDetalle(planeta = "Tatooine", peliculas = listOf("A New Hope"))

        assertNull(detalle.alturaCm)
        assertEquals(1358.0, detalle.masaKg!!, 0.0)
        assertEquals("Desconocido", detalle.anioNacimiento)
        assertEquals("Masculino", detalle.genero)
        assertEquals("Tatooine", detalle.planetaNatal)
        assertEquals(listOf("A New Hope"), detalle.peliculas)
    }

    @Test
    fun `la última página no tiene más resultados`() {
        val pagina = PageDto(
            count = 1,
            next = null,
            previous = null,
            results = listOf(personaje())
        ).toPaginaPersonajes()

        assertFalse(pagina.hayMas)
    }

    @Test
    fun `el género no disponible se muestra como desconocido`() {
        val personaje = personaje(gender = "n/a").toPersonaje()

        assertEquals("Desconocido", personaje.genero)
    }

    private fun personaje(
        url: String = "https://swapi.dev/api/people/1/",
        height: String = "172",
        mass: String = "77",
        birthYear: String = "19BBY",
        gender: String = "male"
    ) = PersonajeDto(
        name = "Luke Skywalker",
        height = height,
        mass = mass,
        birthYear = birthYear,
        gender = gender,
        homeworld = "https://swapi.dev/api/planets/1/",
        films = listOf("https://swapi.dev/api/films/1/"),
        url = url
    )
}
