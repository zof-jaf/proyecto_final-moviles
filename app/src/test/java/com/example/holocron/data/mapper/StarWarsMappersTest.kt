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
    fun `personaje mapper extracts id and reports pagination`() {
        val page = PageDto(
            count = 1,
            next = "https://swapi.dev/api/people/?page=2",
            previous = null,
            results = listOf(personaje(url = "https://swapi.dev/api/people/1/"))
        ).toPaginaPersonajes()

        assertEquals(1, page.personajes.single().id)
        assertTrue(page.hayMas)
    }

    @Test
    fun `detail mapper cleans unknown values and parses comma separated mass`() {
        val detail = personaje(height = "unknown", mass = "1,358")
            .toDetalle(planeta = "Tatooine", peliculas = listOf("A New Hope"))

        assertNull(detail.alturaCm)
        assertEquals(1358.0, detail.masaKg!!, 0.0)
        assertEquals("Tatooine", detail.planetaNatal)
        assertEquals(listOf("A New Hope"), detail.peliculas)
    }

    @Test
    fun `last page has no more results`() {
        val page = PageDto(
            count = 1,
            next = null,
            previous = null,
            results = listOf(personaje())
        ).toPaginaPersonajes()

        assertFalse(page.hayMas)
    }

    private fun personaje(
        url: String = "https://swapi.dev/api/people/1/",
        height: String = "172",
        mass: String = "77"
    ) = PersonajeDto(
        name = "Luke Skywalker",
        height = height,
        mass = mass,
        birthYear = "19BBY",
        gender = "male",
        homeworld = "https://swapi.dev/api/planets/1/",
        films = listOf("https://swapi.dev/api/films/1/"),
        url = url
    )
}
