package com.example.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.holocron.HolocronApp
import com.example.holocron.data.model.Personaje
import com.example.holocron.data.repository.StarWarsRepository
import com.example.holocron.ui.components.aMensajeUsuario
import kotlin.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de la lista de personajes.
 *
 * Expone el estado como StateFlow de solo lectura (nunca expone el MutableStateFlow).
 * Las únicas funciones públicas son cargarMas(), buscar() y reintentar(): la View
 * solo reporta eventos, nunca modifica el estado directamente (UDF).
 */
class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""
    private var ultimaEsBusqueda = false

    init {
        cargarPrimeraPagina()
    }

    /**
     * Carga la página 1 (lista paginada). Se usa en init y al limpiar la búsqueda.
     */
    private fun cargarPrimeraPagina() {
        ultimaEsBusqueda = false
        paginaActual = 1
        ultimaConsulta = ""
        _uiState.value = PersonajesUiState.Loading
        viewModelScope.launch {
            val resultado = repository.obtenerPersonajes(paginaActual)
            _uiState.value = resultado.fold(
                onSuccess = { pagina ->
                    PersonajesUiState.Success(pagina.personajes, pagina.hayMas)
                },
                onFailure = { error ->
                    PersonajesUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    /**
     * Carga la siguiente página y concatena los personajes sin duplicar los previos.
     * Ignora la llamada si ya hay una carga en curso o no hay más páginas.
     * Si falla, conserva la lista ya cargada y llena errorPaginacion (sin ir a Error de pantalla completa).
     */
    fun cargarMas() {
        val actual = _uiState.value
        if (actual !is PersonajesUiState.Success) return
        if (!actual.hayMas || actual.cargandoMas) return

        paginaActual++
        _uiState.value = actual.copy(cargandoMas = true)

        viewModelScope.launch {
            val resultado = repository.obtenerPersonajes(paginaActual)
            val nuevoEstado = resultado.fold(
                onSuccess = { pagina ->
                    val personajesPrevios = (actual as PersonajesUiState.Success).personajes
                    PersonajesUiState.Success(
                        personajes = personajesPrevios + pagina.personajes,
                        hayMas = pagina.hayMas,
                        cargandoMas = false
                    )
                },
                onFailure = { error ->
                    actual.copy(
                        cargandoMas = false,
                        errorPaginacion = error.aMensajeUsuario()
                    )
                }
            )
            _uiState.value = nuevoEstado
        }
    }

    /**
     * Búsqueda por texto en el servidor. Texto en blanco vuelve a la lista paginada.
     * Resultado vacío -> estado Empty con la consulta.
     */
    fun buscar(texto: String) {
        val consulta = texto.trim()
        if (consulta.isEmpty()) {
            cargarPrimeraPagina()
            return
        }
        ultimaEsBusqueda = true
        ultimaConsulta = consulta
        paginaActual = 1
        _uiState.value = PersonajesUiState.Loading

        viewModelScope.launch {
            val resultado = repository.buscarPersonajes(consulta)
            _uiState.value = resultado.fold(
                onSuccess = { personajes ->
                    if (personajes.isEmpty()) {
                        PersonajesUiState.Empty(consulta = consulta)
                    } else {
                        PersonajesUiState.Success(personajes = personajes, hayMas = false)
                    }
                },
                onFailure = { error ->
                    PersonajesUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    /**
     * Repite la última operación que falló (lista paginada o búsqueda).
     */
    fun reintentar() {
        if (ultimaEsBusqueda && ultimaConsulta.isNotEmpty()) {
            buscar(ultimaConsulta)
        } else {
            cargarPrimeraPagina()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
