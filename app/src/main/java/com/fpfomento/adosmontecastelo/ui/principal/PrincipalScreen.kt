package com.fpfomento.adosmontecastelo.ui.principal

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fpfomento.adosmontecastelo.R
import com.fpfomento.adosmontecastelo.ui.theme.ADOSMontecasteloTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipalScreen(
    modifier: Modifier = Modifier,
    desplazamientos: List<Desplazamiento> = desplazamientosDePrueba,
    contador: Int = 0,
    onIncrementar: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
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
            item { ContadorAvisos(contador, onIncrementar) }
            items(desplazamientos, key = { it.id }) { DesplazamientoCard(it) }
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

/** Contador de ejemplo para probar la conservación del estado al rotar (T3). */
@Composable
private fun ContadorAvisos(contador: Int, onIncrementar: () -> Unit) {
    Button(onClick = onIncrementar) { Text("Contador de prueba: $contador") }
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
private fun PrincipalScreenPreview() {
    ADOSMontecasteloTheme { PrincipalScreen() }
}
