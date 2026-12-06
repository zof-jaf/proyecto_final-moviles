package com.example.holocron.ui.detalle

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.ui.components.ErrorView
import com.example.holocron.ui.components.LoadingView

/**
 * Detalle de un personaje con sus datos personales, planeta natal y películas.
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
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val estado = state) {
                is DetalleUiState.Loading -> LoadingView()

                is DetalleUiState.Error -> ErrorView(
                    mensaje = estado.mensaje,
                    onReintentar = viewModel::reintentar
                )

                is DetalleUiState.Success -> DetalleContent(estado.detalle)
            }
        }
    }
}

@Composable
private fun DetalleContent(detalle: DetallePersonaje) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = detalle.nombre,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(20.dp))

        Dato("Altura", formatearAltura(detalle.alturaCm))
        Dato("Peso", formatearMasa(detalle.masaKg))
        Dato("Año de nacimiento", detalle.anioNacimiento)
        Dato("Género", detalle.genero)
        Dato("Planeta natal", detalle.planetaNatal)

        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "Películas",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (detalle.peliculas.isEmpty()) {
            Text(
                text = "Sin películas registradas.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            detalle.peliculas.forEach { pelicula ->
                Text(
                    text = "• $pelicula",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                append("$etiqueta: ")
            }
            append(valor)
        },
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(vertical = 3.dp)
    )
}

private fun formatearAltura(cm: Int?): String = cm?.let { "$it cm" } ?: "Desconocido"

private fun formatearMasa(kg: Double?): String = when {
    kg == null -> "Desconocido"
    kg % 1.0 == 0.0 -> "${kg.toLong()} kg"
    else -> "$kg kg"
}
