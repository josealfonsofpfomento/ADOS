package com.fpfomento.adosmontecastelo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.fpfomento.adosmontecastelo.ui.login.LoginScreen
import com.fpfomento.adosmontecastelo.ui.registro.RegistroScreen
import com.fpfomento.adosmontecastelo.ui.theme.ADOSMontecasteloTheme

private enum class Pantalla { Login, Registro }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ADOSMontecasteloTheme {
                // Navegación mínima sin librerías: una variable con la pantalla actual.
                var pantalla by rememberSaveable { mutableStateOf(Pantalla.Login) }

                BackHandler(enabled = pantalla == Pantalla.Registro) {
                    pantalla = Pantalla.Login
                }

                Scaffold { _ ->
                    when (pantalla) {
                        Pantalla.Login -> LoginScreen(
                            onEntrar = { _, _ -> /* TODO: validar y abrir la pantalla principal */ },
                            onCrearCuenta = { pantalla = Pantalla.Registro },
                        )

                        Pantalla.Registro -> RegistroScreen(
                            onCrearCuenta = { _, _, _, _, _ -> /* TODO: guardar la cuenta */ },
                            onVolver = { pantalla = Pantalla.Login },
                        )
                    }
                }
            }
        }
    }
}
