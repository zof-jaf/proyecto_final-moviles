package com.example.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holocron.data.model.Personaje
import com.example.holocron.ui.components.EmptyView
import com.example.holocron.ui.components.ErrorView
import com.example.holocron.ui.components.LoadingView

/**
 * Pantalla de lista de personajes: busca, lista paginada con "Cargar más",
 * estados Loading / Success / Empty / Error.
 *
 * Solo observa el StateFlow y llama a funciones públicas del ViewModel (UDF).
 * Nunca llama a Retrofit ni al Repository.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit = {}
) {
    val viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val textoBusquedaState = remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Personajes") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Text(text = "←", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Barra de búsqueda
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textoBusquedaState.value,
                    onValueChange = { textoBusquedaState.value = it },
                    label = { Text(text = "Buscar personaje") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { viewModel.buscar(textoBusquedaState.value) }) {
                    Text(text = "Buscar")
                }
            }

            when (val estado = state) {
                is PersonajesUiState.Loading -> LoadingView(Modifier.fillMaxSize())
                is PersonajesUiState.Error -> ErrorView(
                    mensaje = estado.mensaje,
                    onReintentar = viewModel::reintentar,
                    modifier = Modifier.fillMaxSize()
                )
                is PersonajesUiState.Empty -> EmptyView(
                    mensaje = "Ningún registro del Holocrón coincide con «${estado.consulta}»",
                    modifier = Modifier.fillMaxSize()
                )
                is PersonajesUiState.Success -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(items = estado.personajes, key = { it.id }) { personaje ->
                            PersonajeRow(
                                personaje = personaje,
                                onClick = { onPersonajeClick(personaje.id) }
                            )
                        }

                        // Botón "Cargar más" (desaparece en la última página)
                        if (estado.cargandoMas) {
                            item {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
                                )
                            }
                        } else if (estado.hayMas) {
                            item {
                                Button(onClick = { viewModel.cargarMas() }) {
                                    Text(text = "Cargar más")
                                }
                            }
                        }

                        estado.errorPaginacion?.let { error ->
                            item {
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Fila clicable de un personaje: muestra nombre y género.
 */
@Composable
private fun PersonajeRow(personaje: Personaje, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 16.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = personaje.nombre, style = MaterialTheme.typography.titleMedium)
            Text(text = "Género: ${personaje.genero}", style = MaterialTheme.typography.bodySmall)
        }
        Text(text = "›", style = MaterialTheme.typography.titleMedium)
    }
}
