package com.fpfomento.adosmontecastelo.ui.principal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// T4: ViewModel con StateFlow, Cold Flow, SharedFlow de eventos y transformaciones de Flow.
// Código y comentarios generados con IA (Claude Code) y revisados por el autor.

/** Estados de la pantalla principal (quinta parte). */
sealed interface DesplazamientosUiState {
    data object Cargando : DesplazamientosUiState
    data class Exito(val desplazamientos: List<Desplazamiento>) : DesplazamientosUiState
    data class Error(val mensaje: String) : DesplazamientosUiState
}

/** Eventos de una sola emisión (tercera parte): se muestran como Snackbar. */
sealed interface UiEvent {
    data class MostrarSnackbar(val mensaje: String) : UiEvent
}

/** Filtros que escribe el usuario; el ViewModel los transforma con operadores de Flow. */
data class Filtros(val busqueda: String = "", val area: String? = null)

@OptIn(kotlinx.coroutines.FlowPreview::class)
class DesplazamientosViewModel : ViewModel() {

    // ---- Estado de la carga (StateFlow privado mutable + público inmutable) ----
    private val _carga = MutableStateFlow<DesplazamientosUiState>(DesplazamientosUiState.Cargando)

    // ---- Filtros (cuarta parte) ----
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _area = MutableStateFlow<String?>(null)
    val area: StateFlow<String?> = _area.asStateFlow()

    /** Áreas disponibles para los chips de filtro, derivadas de los datos con `map`. */
    val areas: List<String> = desplazamientosDePrueba.map { it.area }.distinct()

    /**
     * Estado final de la UI. `combine` junta carga + búsqueda + área; la búsqueda pasa por `debounce`
     * (espera a que el usuario deje de escribir) y `distinctUntilChanged` (ignora repeticiones), y
     * `map` aplica el filtro a la lista. `stateIn` lo convierte en StateFlow que sobrevive a la rotación.
     */
    val uiState: StateFlow<DesplazamientosUiState> = combine(
        _carga,
        _busqueda.debounce(300).distinctUntilChanged(),
        _area,
    ) { carga, texto, area ->
        when (carga) {
            is DesplazamientosUiState.Exito -> DesplazamientosUiState.Exito(
                carga.desplazamientos.filter { d ->
                    (area == null || d.area == area) &&
                        (texto.isBlank() ||
                            d.concello.contains(texto, ignoreCase = true) ||
                            d.lugar.contains(texto, ignoreCase = true))
                },
            )
            else -> carga
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DesplazamientosUiState.Cargando)

    // ---- Hot Flow de eventos (tercera parte) ----
    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos: SharedFlow<UiEvent> = _eventos.asSharedFlow()

    // ---- Cold Flow (segunda parte) ----
    private val _colectores = MutableStateFlow<Map<Int, Int>>(emptyMap())

    /** Valor actual de cada colector de la cuenta atrás: id del colector -> segundo actual. */
    val colectores: StateFlow<Map<Int, Int>> = _colectores.asStateFlow()
    private var siguienteColector = 1

    /**
     * Cold Flow: no emite nada hasta que alguien lo colecta, y cada colector recibe su propia
     * secuencia desde el principio (5, 4, 3, 2, 1, 0), independiente de los demás.
     */
    private fun cuentaAtras(): Flow<Int> = flow {
        for (segundo in 5 downTo 0) {
            emit(segundo)
            delay(1_000)
        }
    }

    init {
        cargar()
    }

    /** Simula una llamada de red con una corrutina en `viewModelScope`; con `fallar` produce un error. */
    fun cargar(fallar: Boolean = false) {
        viewModelScope.launch {
            _carga.value = DesplazamientosUiState.Cargando
            try {
                delay(1_500) // Latencia simulada de la red.
                if (fallar) throw IllegalStateException("No se pudo conectar con ADOS")
                _carga.value = DesplazamientosUiState.Exito(desplazamientosDePrueba)
                _eventos.emit(UiEvent.MostrarSnackbar("Desplazamientos actualizados"))
            } catch (e: IllegalStateException) {
                _carga.value = DesplazamientosUiState.Error(e.message ?: "Error desconocido")
                _eventos.emit(UiEvent.MostrarSnackbar("Error al actualizar"))
            }
        }
    }

    /** Lanza un colector nuevo del Cold Flow; varios colectores a la vez muestran su independencia. */
    fun lanzarColector() {
        val id = siguienteColector++
        viewModelScope.launch {
            cuentaAtras().collect { segundo -> _colectores.update { it + (id to segundo) } }
            _eventos.emit(UiEvent.MostrarSnackbar("Colector $id terminado"))
        }
    }

    fun onBusquedaChange(texto: String) {
        _busqueda.value = texto
    }

    fun onAreaChange(area: String?) {
        _area.value = if (_area.value == area) null else area
    }
}
