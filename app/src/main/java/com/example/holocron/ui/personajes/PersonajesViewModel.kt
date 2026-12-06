package com.example.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.holocron.HolocronApp
import com.example.holocron.data.repository.StarWarsRepository
import com.example.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado de la lista de personajes: página inicial, resultados de búsqueda,
 * paginación y reintentos.
 */
class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta: String? = null
    private var cargaJob: Job? = null

    init {
        cargarPrimeraPagina()
    }

    fun cargarMas() {
        val actual = _uiState.value as? PersonajesUiState.Success ?: return
        if (!actual.hayMas || actual.cargandoMas) return

        val siguientePagina = paginaActual + 1
        _uiState.value = actual.copy(cargandoMas = true, errorPaginacion = null)

        lanzarCarga {
            repository.obtenerPersonajes(siguientePagina).fold(
                onSuccess = { pagina ->
                    ensureActive()
                    paginaActual = siguientePagina
                    val visibles = (_uiState.value as? PersonajesUiState.Success)?.personajes
                        ?: actual.personajes
                    _uiState.value = PersonajesUiState.Success(
                        personajes = visibles + pagina.personajes,
                        hayMas = pagina.hayMas
                    )
                },
                onFailure = { error ->
                    ensureActive()
                    _uiState.value = actual.copy(
                        cargandoMas = false,
                        errorPaginacion = error.aMensajeUsuario()
                    )
                }
            )
        }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()
        if (consulta.isEmpty()) {
            cargarPrimeraPagina()
            return
        }

        ultimaConsulta = consulta
        paginaActual = 1
        _uiState.value = PersonajesUiState.Loading

        lanzarCarga {
            repository.buscarPersonajes(consulta).fold(
                onSuccess = { personajes ->
                    ensureActive()
                    _uiState.value = if (personajes.isEmpty()) {
                        PersonajesUiState.Empty(consulta)
                    } else {
                        PersonajesUiState.Success(personajes, hayMas = false)
                    }
                },
                onFailure = { error ->
                    ensureActive()
                    _uiState.value = PersonajesUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        val consulta = ultimaConsulta
        if (consulta != null) buscar(consulta) else cargarPrimeraPagina()
    }

    private fun cargarPrimeraPagina() {
        paginaActual = 1
        ultimaConsulta = null
        _uiState.value = PersonajesUiState.Loading

        lanzarCarga {
            repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = { pagina ->
                    ensureActive()
                    _uiState.value = PersonajesUiState.Success(pagina.personajes, pagina.hayMas)
                },
                onFailure = { error ->
                    ensureActive()
                    _uiState.value = PersonajesUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    /**
     * Cancela la carga anterior antes de iniciar otra para que una respuesta
     * lenta no sobrescriba un resultado más reciente.
     */
    private fun lanzarCarga(block: suspend CoroutineScope.() -> Unit) {
        cargaJob?.cancel()
        cargaJob = viewModelScope.launch(block = block)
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
