# ADOSMontecastelo

## 1. Nombre de la aplicación

**ADOSMontecastelo**: app Android que muestra dónde estará la unidad móvil de donación de sangre de ADOS (Sergas) cada semana y avisa cuando pasa por tu zona y ya puedes volver a donar.

## 2. Problema que resuelve

Las unidades móviles de donación cambian de concello cada día y el calendario solo está en una tabla web larga, agrupada por área sanitaria, difícil de consultar desde el móvil. Además, un donante no puede donar en cualquier momento: hay un intervalo mínimo entre donaciones que depende del sexo y la edad.

La app va dirigida a donantes habituales y a quien quiere empezar a donar en Galicia. Les dice qué unidad móvil tienen cerca, cuándo, y si en esa fecha ya pueden donar.

## 3. Funcionalidades principales

- **Consulta de próximos desplazamientos (funcionalidad central):** lista de unidades móviles por fecha, con concello, lugar y horario, filtrable por área sanitaria.
- **Cuenta de usuario:** registro e inicio de sesión con usuario y contraseña. Se guardan sexo y fecha de nacimiento, que se usan para calcular cuándo puede donar.
- **Zona favorita y aviso:** el usuario elige su área sanitaria y recibe una notificación cuando hay una unidad móvil en esa zona en una fecha en la que ya puede donar.
- **Cuándo puedo donar:** a partir de la fecha de la última donación, calcula la próxima fecha posible según las reglas de frecuencia (intervalo mínimo y máximo de donaciones al año, que varía según el sexo; las reglas exactas se contrastarán con ADOS).
- **Historial de donaciones:** el usuario registra sus donaciones y ve la lista con las fechas.

## 4. Pantallas previstas

- **Inicio de sesión:** usuario y contraseña, con acceso al registro.
- **Registro:** crear cuenta con usuario, contraseña, sexo y fecha de nacimiento.
- **Próximos desplazamientos (principal):** lista de unidades móviles ordenada por fecha, con selector de zona e indicador de "puedes donar" en cada tarjeta.
- **Detalle del desplazamiento:** concello, lugar, ubicación exacta, horarios y si es provisional. Permite compartir el dato con un contacto.
- **Mi perfil y próxima donación:** datos del usuario, última donación y fecha desde la que puede volver a donar.
- **Historial de donaciones:** lista de donaciones registradas y formulario para añadir una.
- **Ajustes:** zona favorita, activar o desactivar los avisos y cerrar sesión.

## 5. Modelo de datos inicial

| Entidad | Campos |
|---|---|
| `Usuario` | `id`, `nombreUsuario`, `contrasenaHash`, `sexo`, `fechaNacimiento`, `zonaFavorita` |
| `Desplazamiento` | `id`, `fecha`, `area`, `concello`, `lugar`, `ubicacion`, `horarios` (lista de tramos `desde`/`hasta`), `horarioPorDeterminar`, `provisional` |
| `Donacion` | `id`, `usuarioId`, `fecha` |
| `Preferencias` | `usuarioId`, `zona`, `avisosActivados` |

La contraseña nunca se guarda en claro, solo su hash.

## 6. Fuente de datos externa

**API propia `ados-desplazamientos`**, publicada con GitHub Pages:

```
https://josealfonsofpfomento.github.io/ados-desplazamientos/desplazamientos.json
```

Es un JSON generado a partir de la web oficial <https://ados.sergas.gal/cartafol/proximos-desprazamentos>, que no ofrece API. Un script de Python lee la tabla y regenera el archivo cuando se ejecuta a mano el workflow de GitHub Actions del repositorio <https://github.com/josealfonsofpfomento/ados-desplazamientos>. Se consume en modo lectura con Retrofit (tema 6).

## 7. Boceto de la pantalla principal

![Boceto de la pantalla principal](docs/boceto.png)
