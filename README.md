# ADOSMontecastelo

## 1. Nombre de la aplicación

**ADOSMontecastelo**: app Android que muestra dónde estará la unidad móvil de donación de sangre de ADOS (Sergas) cada semana, cuánto te queda para llegar, y avisa cuando pasa por tu zona y ya puedes volver a donar.

## 2. Problema que resuelve

Las unidades móviles de donación cambian de concello cada día y el calendario solo está en una tabla web larga, agrupada por área sanitaria, difícil de consultar desde el móvil. Además, un donante no puede donar en cualquier momento: hay un intervalo mínimo entre donaciones que depende del sexo y la edad.

La app va dirigida a donantes habituales y a quien quiere empezar a donar en Galicia. Les dice qué unidad móvil tienen cerca, a qué distancia está, cuándo, y si en esa fecha ya pueden donar.

## 3. Funcionalidades principales

- **Consulta de próximos desplazamientos (funcionalidad central):** lista de unidades móviles por fecha, con concello, lugar y horario, filtrable por área sanitaria y con la distancia aproximada desde la posición del usuario.
- **Cómo llegar:** desde el detalle de un desplazamiento se abre la app de mapas del dispositivo (Google Maps u otra) con la búsqueda `lugar, concello, Galicia`.
- **Cuenta de usuario:** registro e inicio de sesión con usuario y contraseña. Se guardan sexo y fecha de nacimiento, que se usan para calcular cuándo puede donar.
- **Zona favorita y aviso:** el usuario elige su área sanitaria y recibe una notificación cuando hay una unidad móvil en esa zona en una fecha en la que ya puede donar.
- **Cuándo puedo donar:** a partir de la fecha de la última donación, calcula la próxima fecha posible según las reglas de frecuencia (intervalo mínimo y máximo de donaciones al año, que varía según el sexo; las reglas exactas se contrastarán con ADOS).
- **Historial de donaciones:** el usuario registra sus donaciones y ve la lista con las fechas.
- **Compartir:** invitar a un contacto por SMS con la fecha y el lugar de un desplazamiento.

## 4. Pantallas previstas

- **Inicio de sesión:** usuario y contraseña, con acceso al registro.
- **Registro:** crear cuenta con usuario, contraseña, sexo, fecha de nacimiento y, opcionalmente, última donación.
- **Próximos desplazamientos (principal):** lista de unidades móviles ordenada por fecha, con selector de zona, distancia aproximada e indicador de "puedes donar" en cada tarjeta.
- **Detalle del desplazamiento:** concello, lugar, ubicación exacta, horarios y si es provisional. Botones para **Cómo llegar**, compartir por SMS y registrar que se ha donado allí.
- **Mi perfil y próxima donación:** datos del usuario, última donación, donaciones de este año y fecha desde la que puede volver a donar.
- **Historial de donaciones:** lista de donaciones registradas y formulario para añadir una.
- **Ajustes:** zona favorita, activar o desactivar los avisos, antelación del aviso y cerrar sesión.

Mockups de todas las pantallas (los datos son de ejemplo):

| 1. Principal | 2. Detalle | 3. Inicio de sesión | 4. Registro |
|---|---|---|---|
| <img src="docs/pantallas/01-principal.png" width="180" alt="Pantalla principal"> | <img src="docs/pantallas/02-detalle.png" width="180" alt="Detalle del desplazamiento"> | <img src="docs/pantallas/03-login.png" width="180" alt="Inicio de sesión"> | <img src="docs/pantallas/04-registro.png" width="180" alt="Registro"> |

| 5. Perfil | 6. Historial | 7. Ajustes |
|---|---|---|
| <img src="docs/pantallas/05-perfil.png" width="180" alt="Mi perfil"> | <img src="docs/pantallas/06-historial.png" width="180" alt="Historial de donaciones"> | <img src="docs/pantallas/07-ajustes.png" width="180" alt="Ajustes"> |

## 5. Modelo de datos inicial

| Entidad | Campos |
|---|---|
| `Usuario` | `id`, `nombreUsuario`, `contrasenaHash`, `sexo`, `fechaNacimiento`, `zonaFavorita` |
| `Desplazamiento` | `id`, `fecha`, `area`, `concello`, `lugar`, `ubicacion`, `lat`, `lon`, `horarios` (lista de tramos `desde`/`hasta`), `horarioPorDeterminar`, `provisional` |
| `Donacion` | `id`, `usuarioId`, `fecha` |
| `Preferencias` | `usuarioId`, `zona`, `avisosActivados`, `antelacionAviso` |

La contraseña nunca se guarda en claro, solo su hash. `lat` y `lon` son las coordenadas del centro del concello, así que las distancias son aproximadas.

## 6. Fuente de datos externa

**API propia `ados-desplazamientos`**, publicada con GitHub Pages:

```
https://josealfonsofpfomento.github.io/ados-desplazamientos/desplazamientos.json
```

Es un JSON generado a partir de la web oficial <https://ados.sergas.gal/cartafol/proximos-desprazamentos>, que no ofrece API. Un script de Python lee la tabla, normaliza los textos y añade las coordenadas de cada concello (OpenStreetMap/Nominatim) cuando se ejecuta a mano el workflow de GitHub Actions del repositorio <https://github.com/josealfonsofpfomento/ados-desplazamientos>. Se consume en modo lectura con Retrofit (tema 6).

Datos de mapas © colaboradores de OpenStreetMap.

## 7. Boceto de la pantalla principal

![Boceto de la pantalla principal](docs/boceto.png)

## 8. Estado de desarrollo

**T02 · Desarrollo inicial (`v2.0`)**: proyecto con `minSdk = 34` y paquete `com.fpfomento.adosmontecastelo`,
interfaz con Jetpack Compose y Material 3:

- Pantallas de inicio de sesión y registro.
- Pantalla principal **Próximos desplazamientos**: `Scaffold` con `TopAppBar`, texto que describe la
  funcionalidad, imagen (gota de sangre) y `LazyColumn` con desplazamientos de prueba que siguen el modelo de
  datos de la sección 5 (`Desplazamiento` con fecha, área, concello, lugar, horarios y estado provisional).
- Navegación mínima sin librerías: Login → Principal, Registro → Principal.

Los datos de la lista son de prueba; se sustituirán por la API `ados-desplazamientos` en tareas posteriores.

**T03 · Estructura de la aplicación (`v3.0`)**

- **Ciclo de vida** (`MainActivity`): logs con el TAG `ADOS_MAIN` en `onCreate`, `onStart`, `onResume`,
  `onPause`, `onStop`, `onRestart`, `onDestroy` y `onLowMemory`. Un contador de prueba (pantalla principal)
  se guarda en `onSaveInstanceState()` y se restaura en `onCreate()` con `savedInstanceState`.
- **Application** (`AdosApplication`): declarada en el Manifest, con logs (`ADOS_APP`) en `onCreate`,
  `onLowMemory` y `onConfigurationChanged`.
- **Room**: dependencias `room-runtime`, `room-ktx` y `room-compiler` (con KSP) en el catálogo de versiones.
  Extra: entidad `Donacion`, `DonacionDao` y `AdosDatabase` en `data/DonacionRoom.kt`.
- **Manifest**: nombre de la app «ADOS Donantes», permiso `INTERNET`, `MainActivity` fijada en vertical
  (`screenOrientation="portrait"`) e icono propio (gota de sangre sobre fondo rojo).

> Nota: con la orientación fija en vertical la pantalla no rota, así que el log de `onDestroy` con
> `rotación=true` solo aparece si se fuerza un cambio de configuración (por ejemplo, tema oscuro o idioma).

Made by IA: el código nuevo de esta tarea se ha generado con IA (Claude Code) y lo ha revisado el autor.

**T04 · ViewModel y Coroutines (`v4.0`)**

- **ViewModels y estado**
  - `LoginViewModel`: `LoginUiState` (usuario y contraseña) como `StateFlow`; la pantalla de login ya no guarda estado local.
  - `DesplazamientosViewModel`: gestiona la pantalla principal (carga, búsqueda, filtro por área, colectores del Cold Flow y eventos).
  - Los estados se exponen como `StateFlow` inmutable (`MutableStateFlow` privado + `asStateFlow()`), se recogen con `collectAsStateWithLifecycle()` y sobreviven a la rotación.
- **Estados de UI:** `DesplazamientosUiState` (`sealed interface`) con `Cargando`, `Exito(lista)` y `Error(mensaje)`; la pantalla muestra un indicador, la lista o un mensaje con «Reintentar» según el estado.
- **Operaciones asíncronas:** `cargar()` lanza una corrutina en `viewModelScope` que simula la red con `delay(1500)`, muestra el indicador de carga y captura errores con `try/catch` (el botón «Simular error» fuerza un fallo).
- **Cold Flow:** `cuentaAtras()` es un `flow {}` que emite 5 a 0. Cada pulsación de «Lanzar colector» crea un colector nuevo; al lanzar varios con unos segundos de diferencia, cada uno cuenta su propia secuencia desde 5, lo que demuestra que el flow es frío.
- **Hot Flow:** `MutableSharedFlow<UiEvent>` + `asSharedFlow()`. Los eventos («Desplazamientos actualizados», «Error al actualizar», «Colector N terminado») se muestran como Snackbar con `LaunchedEffect`.
- **Transformaciones de Flow:** la búsqueda por concello o lugar y el filtro por área usan `combine` (carga + texto + área), `debounce(300)` y `distinctUntilChanged()` sobre el texto, `map` para filtrar la lista y `stateIn` para exponer el resultado como `StateFlow`.

Made by IA: el código de esta tarea se ha generado con IA (Claude Code) y lo ha revisado el autor.
