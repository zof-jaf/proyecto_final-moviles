package com.example.holocron.ui.peliculas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holocron.ui.components.ErrorView
import com.example.holocron.ui.components.LoadingView

/**
 * Pantalla de películas: una tarjeta por película, ordenadas por episodio (1 → 6).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeliculasScreen(onVolver: () -> Unit = {}) {
    val viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Películas") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Text(text = "←", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val estado = state) {
            is PeliculasUiState.Loading -> LoadingView(Modifier.fillMaxSize())
            is PeliculasUiState.Error -> ErrorView(
                mensaje = estado.mensaje,
                onReintentar = viewModel::reintentar,
                modifier = Modifier.fillMaxSize()
            )
            is PeliculasUiState.Success -> Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(items = estado.peliculas, key = { it.id }) { pelicula ->
                        PeliculaRow(pelicula = pelicula)
                    }
                }
            }
        }
    }
}

@Composable
private fun PeliculaRow(pelicula: com.example.holocron.data.model.Pelicula) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                style = MaterialTheme.typography.titleLarge
            )
            Text(text = "Director: ${pelicula.director}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Estreno: ${pelicula.fechaEstreno}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
