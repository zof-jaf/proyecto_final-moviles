package com.example.holocron.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.holocron.HolocronApp
import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.data.repository.StarWarsRepository
import com.example.holocron.ui.components.aMensajeUsuario
import kotlin.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del detalle de un personaje.
 *
 * Al rotar, el Composable se recrea y LaunchedEffect(id) vuelve a llamar cargar(id),
 * pero el ViewModel sobrevive. Por eso cargar(id) ignora la llamada si ya cargó
 * (o está cargando) ese mismo id: no hay peticiones duplicadas al rotar.
 *
 * reintentar() fuerza la recarga del último id cargado.
 */
class DetalleViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var ultimoIdCargado = -1
    private var cargandoId = -1

    /**
     * Carga el detalle del personaje. No vuelve a pedir los datos si ya se cargó
     * este id (o se está cargando), evitando peticiones duplicadas al rotar.
     */
    fun cargar(id: Int) {
        if (id == ultimoIdCargado || id == cargandoId) return
        cargandoId = id
        _uiState.value = DetalleUiState.Loading

        viewModelScope.launch {
            val resultado = repository.obtenerDetalle(id)
            cargandoId = -1
            ultimoIdCargado = id
            _uiState.value = resultado.fold(
                onSuccess = { detalle -> DetalleUiState.Success(detalle) },
                onFailure = { error -> DetalleUiState.Error(error.aMensajeUsuario()) }
            )
        }
    }

    /**
     * Fuerza la recarga del último id (botón "Reintentar" de la pantalla de detalle).
     */
    fun reintentar() {
        val id = ultimoIdCargado
        if (id == -1) return
        cargandoId = -1
        _uiState.value = DetalleUiState.Loading
        viewModelScope.launch {
            val resultado = repository.obtenerDetalle(id)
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
