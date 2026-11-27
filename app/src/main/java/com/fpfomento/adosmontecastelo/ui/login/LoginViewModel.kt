package com.fpfomento.adosmontecastelo.ui.login

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// T4: estado del login en un ViewModel (StateFlow inmutable). Generado con IA (Claude Code) y revisado por el autor.
data class LoginUiState(
    val usuario: String = "",
    val contrasena: String = "",
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsuarioChange(nuevo: String) {
        _uiState.update { it.copy(usuario = nuevo) }
    }

    fun onContrasenaChange(nueva: String) {
        _uiState.update { it.copy(contrasena = nueva) }
    }
}
