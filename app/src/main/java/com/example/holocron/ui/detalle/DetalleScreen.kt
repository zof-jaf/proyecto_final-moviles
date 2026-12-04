package com.example.holocron.ui.detalle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.ui.components.ErrorView
import com.example.holocron.ui.components.LoadingView

/**
 * Pantalla de detalle de un personaje.
 *
 * Llama viewModel.cargar(id) dentro de LaunchedEffect(id). El ViewModel ignora
 * llamadas duplicadas al rotar, por lo que no hay petición repetida.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(id: Int, onVolver: () -> Unit = {}) {
    val viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(id) {
        viewModel.cargar(id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Text(text = "←", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (val estado = state) {
                is DetalleUiState.Loading -> LoadingView(Modifier.fillMaxSize())
                is DetalleUiState.Error -> ErrorView(
                    mensaje = estado.mensaje,
                    onReintentar = viewModel::reintentar,
                    modifier = Modifier.fillMaxSize()
                )
                is DetalleUiState.Success -> DetalleContent(
                    detalle = estado.detalle,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

/**
 * Contenido del detalle: nombre, altura, peso, año, género, planeta natal y películas.
 * "unknown" se muestra como "Desconocido" (la conversión ya ocurrió en el mapper).
 */
@Composable
private fun DetalleContent(detalle: DetallePersonaje, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = detalle.nombre, style = MaterialTheme.typography.headlineMedium)
        Text(text = "Altura: ${formatearAltura(detalle.alturaCm)}", style = MaterialTheme.typography.bodyLarge)
        Text(text = "Peso: ${formatearMasa(detalle.masaKg)}", style = MaterialTheme.typography.bodyLarge)
        Text(text = "Año de nacimiento: ${detalle.anioNacimiento}", style = MaterialTheme.typography.bodyLarge)
        Text(text = "Género: ${detalle.genero}", style = MaterialTheme.typography.bodyLarge)
        Text(text = "Planeta natal: ${detalle.planetaNatal}", style = MaterialTheme.typography.bodyLarge)
        Text(
            text = "Películas:",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp)
        )
        detalle.peliculas.forEach { pelicula ->
            Text(
                text = "• $pelicula",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}

private fun formatearAltura(cm: Int?): String = cm?.let { "$it cm" } ?: "Desconocido"
private fun formatearMasa(kg: Double?): String = kg?.let { "$kg kg" } ?: "Desconocido"
