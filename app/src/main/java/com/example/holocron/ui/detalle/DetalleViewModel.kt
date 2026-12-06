package com.example.holocron.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.holocron.HolocronApp
import com.example.holocron.data.repository.StarWarsRepository
import com.example.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado del detalle de un personaje.
 *
 * El ViewModel recuerda el id cargado para no repetir la petición cuando la
 * pantalla se recompone o se gira el dispositivo.
 */
class DetalleViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var personajeId: Int? = null
    private var cargaJob: Job? = null

    fun cargar(id: Int) {
        if (id == personajeId) return
        cargarDetalle(id)
    }

    fun reintentar() {
        personajeId?.let(::cargarDetalle)
    }

    private fun cargarDetalle(id: Int) {
        personajeId = id
        cargaJob?.cancel()
        _uiState.value = DetalleUiState.Loading

        cargaJob = viewModelScope.launch {
            val resultado = repository.obtenerDetalle(id)
            ensureActive()
            _uiState.value = resultado.fold(
                onSuccess = { detalle -> DetalleUiState.Success(detalle) },
                onFailure = { error -> DetalleUiState.Error(error.aMensajeUsuario()) }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                DetalleViewModel(app.container.repository)
            }
        }
    }
}
