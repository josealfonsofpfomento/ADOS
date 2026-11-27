package com.fpfomento.adosmontecastelo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.fpfomento.adosmontecastelo.ui.login.LoginScreen
import com.fpfomento.adosmontecastelo.ui.principal.PrincipalScreen
import com.fpfomento.adosmontecastelo.ui.registro.RegistroScreen
import com.fpfomento.adosmontecastelo.ui.theme.ADOSMontecasteloTheme

private enum class Pantalla { Login, Registro, Principal }

/**
 * T3, parte 1: ciclo de vida de la Activity con logs y conservación del estado en rotaciones.
 * Logs y comentarios generados con IA (Claude Code) y revisados por el autor.
 */
class MainActivity : ComponentActivity() {

    // Contador de ejemplo. Vive en la Activity y se guarda en onSaveInstanceState().
    private var contador by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // savedInstanceState es null en el primer arranque y trae el Bundle tras rotar o recrear.
        contador = savedInstanceState?.getInt(CLAVE_CONTADOR, 0) ?: 0
        Log.d(TAG, "onCreate: abierta (restaurada=${savedInstanceState != null}, contador=$contador)")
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
                            onEntrar = { _, _ -> pantalla = Pantalla.Principal },
                            onCrearCuenta = { pantalla = Pantalla.Registro },
                        )

                        Pantalla.Principal -> PrincipalScreen(
                            contador = contador,
                            onIncrementar = { contador++ },
                        )

                        Pantalla.Registro -> RegistroScreen(
                            onCrearCuenta = { _, _, _, _, _ -> pantalla = Pantalla.Principal },
                            onVolver = { pantalla = Pantalla.Login },
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: la Activity es visible")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: la Activity está en primer plano (restaurada tras minimizar)")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: pierde el foco (minimizada o a punto de rotar)")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop: ya no es visible")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart: vuelve de onStop sin recrearse")
    }

    override fun onDestroy() {
        super.onDestroy()
        // isChangingConfigurations distingue una rotación de un cierre real.
        Log.d(TAG, "onDestroy: destruida (rotación=$isChangingConfigurations, cierre=$isFinishing)")
    }

    @Deprecated("Deprecado desde API 34; se mantiene porque lo pide la tarea")
    override fun onLowMemory() {
        super.onLowMemory()
        Log.w(TAG, "onLowMemory: poca memoria en el dispositivo")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(CLAVE_CONTADOR, contador)
        Log.d(TAG, "onSaveInstanceState: guardado contador=$contador")
    }

    private companion object {
        const val TAG = "ADOS_MAIN"
        const val CLAVE_CONTADOR = "contador"
    }
}
