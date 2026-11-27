package com.fpfomento.adosmontecastelo.ui.principal

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fpfomento.adosmontecastelo.R
import com.fpfomento.adosmontecastelo.ui.theme.ADOSMontecasteloTheme

// Pantalla principal (T2) conectada al ViewModel (T4). Generada con IA (Claude Code) y revisada por el autor.

@Composable
fun PrincipalScreen(
    modifier: Modifier = Modifier,
    contador: Int = 0,
    onIncrementar: () -> Unit = {},
    viewModel: DesplazamientosViewModel = viewModel(),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val area by viewModel.area.collectAsStateWithLifecycle()
    val colectores by viewModel.colectores.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Hot Flow: cada evento del SharedFlow se muestra una sola vez como Snackbar.
    LaunchedEffect(Unit) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                is UiEvent.MostrarSnackbar -> snackbarHostState.showSnackbar(evento.mensaje)
            }
        }
    }

    PrincipalContent(
        estado = estado,
        busqueda = busqueda,
        areaSeleccionada = area,
        areas = viewModel.areas,
        colectores = colectores,
        contador = contador,
        snackbarHostState = snackbarHostState,
        onBusquedaChange = viewModel::onBusquedaChange,
        onAreaChange = viewModel::onAreaChange,
        onActualizar = { viewModel.cargar() },
        onSimularError = { viewModel.cargar(fallar = true) },
        onLanzarColector = viewModel::lanzarColector,
        onIncrementar = onIncrementar,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrincipalContent(
    estado: DesplazamientosUiState,
    busqueda: String,
    areaSeleccionada: String?,
    areas: List<String>,
    colectores: Map<Int, Int>,
    contador: Int,
    snackbarHostState: SnackbarHostState,
    onBusquedaChange: (String) -> Unit,
    onAreaChange: (String?) -> Unit,
    onActualizar: () -> Unit,
    onSimularError: () -> Unit,
    onLanzarColector: () -> Unit,
    onIncrementar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Próximos desplazamientos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Cabecera() }
            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = onBusquedaChange,
                    label = { Text("Buscar concello o lugar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    areas.forEach { a ->
                        FilterChip(
                            selected = a == areaSeleccionada,
                            onClick = { onAreaChange(a) },
                            label = { Text(a) },
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onActualizar) { Text("Actualizar") }
                    OutlinedButton(onClick = onSimularError) { Text("Simular error") }
                }
            }
            when (estado) {
                DesplazamientosUiState.Cargando -> item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is DesplazamientosUiState.Error -> item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = onActualizar) { Text("Reintentar") }
                    }
                }

                is DesplazamientosUiState.Exito ->
                    if (estado.desplazamientos.isEmpty()) {
                        item { Text("Ningún desplazamiento coincide con la búsqueda.") }
                    } else {
                        items(estado.desplazamientos, key = { it.id }) { DesplazamientoCard(it) }
                    }
            }
            item { DemoColdFlow(colectores, onLanzarColector) }
            item { Button(onClick = onIncrementar) { Text("Contador de prueba (T3): $contador") } }
        }
    }
}

@Composable
private fun Cabecera() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.ic_gota),
            contentDescription = "Gota de sangre, logo de la app",
            modifier = Modifier.size(72.dp),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = "Consulta dónde estará la unidad móvil de donación de sangre " +
                "de ADOS cada semana y cuándo puedes volver a donar.",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/** Cold Flow: cada pulsación crea un colector nuevo con su propia cuenta atrás independiente. */
@Composable
private fun DemoColdFlow(colectores: Map<Int, Int>, onLanzar: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Cold Flow: aviso de próxima unidad", fontWeight = FontWeight.Bold)
            Text(
                "Cada colector recibe su propia secuencia 5 a 0. Pulsa varias veces con " +
                    "unos segundos de diferencia.",
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedButton(onClick = onLanzar) { Text("Lanzar colector") }
            colectores.forEach { (id, segundo) ->
                Text("Colector $id: $segundo")
                if (segundo > 0) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun DesplazamientoCard(d: Desplazamiento) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "${d.fecha} · ${d.concello}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(d.ubicacion, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = d.horarios.joinToString(" y ") { "${it.desde} - ${it.hasta}" },
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = if (d.provisional) "${d.area} · provisional" else d.area,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrincipalPreview() {
    ADOSMontecasteloTheme {
        PrincipalContent(
            estado = DesplazamientosUiState.Exito(desplazamientosDePrueba),
            busqueda = "",
            areaSeleccionada = null,
            areas = desplazamientosDePrueba.map { it.area }.distinct(),
            colectores = emptyMap(),
            contador = 0,
            snackbarHostState = remember { SnackbarHostState() },
            onBusquedaChange = {},
            onAreaChange = {},
            onActualizar = {},
            onSimularError = {},
            onLanzarColector = {},
            onIncrementar = {},
        )
    }
}
