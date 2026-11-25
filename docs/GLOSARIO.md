# Glosario por ítem de la defensa: qué es cada pieza y cómo se conecta

Ordenado igual que los 9 puntos que pide la pauta. En cada ítem: **conceptos**, **archivos**, **cómo se conecta con el resto** y **qué decir/mostrar**.

## Mapa general (de dónde a dónde viajan los datos)

```
 Usuario toca un botón
        │  evento (onClick)
        ▼
 Composable (ui/pantallas)  ──llama──▶  AlertaViewModel (viewmodel)
        ▲                                   │  valida con ValidadorAlerta (validacion)
        │ recompone                         │  llama
        │                                   ▼
 StateFlow<AlertaUiState>  ◀──Flow──  RepositorioAlarma (repositorio)
                                          │              │
                                   1° guarda│              │2° envía (si hay red)
                                          ▼              ▼
                              Room: AlertaDao ─▶ SQLite   Retrofit: ApiService ─▶ EC2 Spring Boot ─▶ RDS MySQL
                              (data/local)               (data/remote)            (backend/)            │
                                                                                       ▲                 │
                                                                    Panel web del profesor (index.html) ┘
```

---

## 1️⃣ Configuración del entorno

| Término | Qué es | Dónde / cómo se conecta |
|---|---|---|
| **Gradle** | Herramienta que compila, descarga librerías y corre pruebas. | `build.gradle.kts` (raíz y `app/`), `gradlew`. |
| **Version Catalog** | Lista central de versiones de librerías. | `gradle/libs.versions.toml` → se usa como `libs.androidx.room.runtime` en `app/build.gradle.kts`. |
| **AGP** | Android Gradle Plugin (9.4.1): sabe compilar apps Android. Trae Kotlin integrado (*built-in Kotlin*). | Plugin `com.android.application`. |
| **KSP** | Kotlin Symbol Processing: lee anotaciones (`@Entity`, `@Dao`) y **genera** el código de Room (`AppDatabase_Impl`). Reemplaza a `annotationProcessor`, que no funciona con Kotlin. | `ksp(libs.androidx.room.compiler)`. |
| **compileSdk / minSdk / targetSdk** | API con la que se compila (36) / mínima soportada (24 = Android 7) / comportamiento objetivo (34). | `defaultConfig`. |
| **BuildConfig** | Clase generada con constantes de compilación. | `BuildConfig.API_BASE_URL` sale de `gradle.properties → zaror.apiBaseUrl`; se usa en `di/ContenedorApp`. |
| **manifestPlaceholders** | Variables que se inyectan en el `AndroidManifest.xml`. | `${MAPS_API_KEY}` ← `local.properties`. |
| **Emulador / 10.0.2.2** | `10.0.2.2` es "el localhost de tu PC" visto desde el emulador. | URL por defecto del backend cuando corre en el PC. |

**Qué decir:** "Abrimos el proyecto en Android Studio, sincronizamos Gradle, Room se genera con KSP y la URL del servidor se configura en `gradle.properties` sin tocar código."

---

## 2️⃣ Estructura y arquitectura MVVM

| Capa / paquete | Responsabilidad | Archivos | Se conecta con |
|---|---|---|---|
| **Model** `modelo/` | Datos puros de la app, sin Android. | `Alerta`, `EstadoAlerta`, `Rol`, `TipoIncidente`, `FallaSistema` | Lo usan todas las capas. |
| **Validación** `validacion/` | Reglas del formulario. | `ValidadorAlerta`, `ResultadoValidacion` | ViewModel la llama. |
| **Data local** `data/local/` | Base SQLite con Room. | `AlertaEntity` (tabla), `AlertaDao` (SQL), `AppDatabase` (singleton) | Repository. |
| **Data remota** `data/remote/` | API REST con Retrofit + Gson. | `ApiService` (endpoints), `RetrofitClient`, `Dtos` | Repository → backend AWS. |
| **Mappers** `data/AlertaMapper.kt` | Convierte Entity ↔ Modelo → DTO. | `aModelo()`, `aEntity()`, `aDto()` | Repository. |
| **Repository** `repositorio/` | **Única puerta a los datos**: decide guardar local, enviar a AWS, reintentar. | `RepositorioAlarma` | DAO + API ↔ ViewModel. |
| **ViewModel** `viewmodel/` | Lógica de pantalla y **estado** (`StateFlow`). Sobrevive a la rotación. | `AlertaViewModel`, `AlertaUiState`, `FormularioAlerta` | Repository ↔ UI. |
| **View** `ui/` | Composables: solo dibujan el estado y avisan eventos. | `MainActivity`, `AppZaror`, `pantallas/*`, `componentes/*`, `theme/*` | ViewModel. |
| **Navegación** `navegacion/` | Rutas como constantes. | `Rutas` | `AppZaror` (NavHost). |
| **DI manual** `di/` | Arma las piezas (Room + Retrofit + fotos) y se las pasa al repositorio. | `ContenedorApp` | `MainActivity` → `AlertaViewModel.Fabrica`. |
| **Util** `util/` | Recursos nativos y formato. | `AlmacenFotos`, `NotificacionesManager`, `FormatoUtil` | Pantallas, Repository, ViewModel. |

| Término | Definición corta |
|---|---|
| **MVVM** | Model–View–ViewModel. La vista no tiene lógica; el ViewModel no conoce la vista; el modelo no conoce a ninguno. Facilita probar y cambiar partes por separado. |
| **Inyección de dependencias** | Pasar por constructor lo que una clase necesita (`RepositorioAlarma(dao, api, ...)`). En las pruebas se pasan *fakes*. |
| **Factory (`AlertaViewModel.Fabrica`)** | Le dice a Android cómo crear el ViewModel con parámetros. |
| **Single-Activity** | Una sola `MainActivity`; las "pantallas" son destinos del NavHost. |
| **Offline-first** | Siempre se guarda primero en el teléfono; la nube es secundaria. |

**Justificación MVVM:** separa responsabilidades (mantenibilidad), permite pruebas sin emulador (el ViewModel y el Repository tienen > 90 % de cobertura) y el estado no se pierde al rotar.

---

## 3️⃣ Diseño visual y usabilidad

| Término | Dónde | Para qué |
|---|---|---|
| **Material Design 3** | `material3`, `ui/theme/Theme.kt`, `Color.kt` | Sistema de diseño de Google: colores por rol (`primary`, `error`, `secondaryContainer`), tipografía, formas. |
| **`colorScheme`** | `Theme.kt` | Paleta clara/oscura; los componentes la leen con `MaterialTheme.colorScheme.*`. |
| **Scaffold** | `AppZaror.kt` | Esqueleto: `topBar`, `bottomBar`, `snackbarHost`, contenido. |
| **TopAppBar / NavigationBar / Badge** | `AppZaror.kt` | Barra superior (título, volver, sincronizar con contador) e inferior (3 perfiles). |
| **NavHost / NavController / ruta** | `AppZaror.kt`, `navegacion/Rutas.kt` | `navController.navigate("detalle/5")`; `popBackStack()` vuelve. Argumento `{idAlerta}` de tipo `LongType`. |
| **`launchSingleTop` / `popUpTo` / `saveState`** | `irA()` en `AppZaror.kt` | La barra inferior no apila pantallas repetidas y recuerda el scroll. |
| **Jerarquía visual** | Pantallas | Botón de pánico rojo y grande arriba, título en `ExtraBold`, info secundaria en gris (`onSurfaceVariant`), chips de color por estado. |
| **LazyColumn** | Pantallas | Lista eficiente: solo dibuja lo visible. `key = { it.id }` evita redibujar todo. |
| **Responsivo** | `Modifier.weight(1f)`, `fillMaxWidth()`, `adjustResize` | Se adapta al ancho; el teclado no tapa el formulario. |
| **Snackbar** | `AppZaror.kt` | Mensajes no bloqueantes (éxito, errores, sincronización). |
| **AlertDialog** | `PantallaDetalle.kt` | Confirmación antes de borrar (prevención de errores, heurística de Nielsen). |

---

## 4️⃣ Formularios y validación

| Término | Dónde | Cómo se conecta |
|---|---|---|
| **`ValidadorAlerta`** | `validacion/` | Funciones puras que devuelven el mensaje de error o `null`. Reglas: obligatorio, mínimo 4/5 caracteres, debe tener letras o números, máximo 200. |
| **`ResultadoValidacion.esValido`** | `validacion/` | `true` si ambos errores son `null`. |
| **`validarFormulario()`** | ViewModel | Al tocar "EMITIR" valida todo y guarda los errores en `FormularioAlerta`. |
| **Validación en tiempo real** | `onUbicacionChange()` | Si el campo **ya tenía error**, se revalida en cada tecla (el error desaparece al corregir). No molesta antes del primer intento. |
| **`isError`** | `CampoValidado` | Borde y etiqueta en rojo. |
| **`trailingIcon`** | `CampoValidado` | ⚠️ si hay error, ✅ si es válido. |
| **`supportingText`** | `CampoValidado` | Mensaje bajo el campo + contador `n/200`. |
| **`FilterChip`** | `ContenidoVecino` | Selección del tipo de incidente (grilla 2×2). |

**Comportamiento con datos inválidos (para demostrar):** campos vacíos → EMITIR → ambos en rojo con ícono y mensaje + Snackbar "Revisa los campos marcados en rojo"; escribir "Los Jazmines #425" → el error de ubicación desaparece al instante.

---

## 5️⃣ Gestión del estado

| Término | Definición | En el proyecto |
|---|---|---|
| **Estado** | Datos que, si cambian, deben cambiar la pantalla. | `AlertaUiState` (rol, alertas, formulario, enviando, mensaje, mostrarExito). |
| **`MutableStateFlow` / `StateFlow`** | Contenedor observable de un valor; privado-mutable dentro del ViewModel, público-solo-lectura hacia la UI. | `_estado` / `estado`. |
| **`update { it.copy(...) }`** | Cambio atómico creando una copia nueva (inmutabilidad). | Todas las funciones del ViewModel. |
| **`collectAsStateWithLifecycle()`** | Convierte el StateFlow en `State` de Compose y deja de escuchar cuando la app está en segundo plano. | `AppZaror.kt`. |
| **Recomposición** | Compose vuelve a ejecutar los Composables cuyo estado cambió. | Automático. |
| **`remember` / `rememberSaveable`** | Estado local de un Composable (sobrevive a recomposición / a rotación). | `expandido` en la tarjeta, `atendiendo` en Encargado. |
| **Flow de Room** | `observarAlertas()` emite la lista cada vez que cambia la tabla. | `init {}` del ViewModel lo recolecta → `alertas` se actualiza solo. |
| **Flujo unidireccional (UDF)** | Estado baja ↓, eventos suben ↑. | `ContenidoVecino(estado, acciones)`. |
| **`viewModelScope.launch`** | Corrutina que se cancela sola si el ViewModel muere. | Guardar, sincronizar, eventos. |
| **`LaunchedEffect`** | Efecto que se ejecuta cuando cambia una clave. | Mostrar Snackbar, notificación y ocultar banner a los 3 s. |

**Estructuras de control y su efecto en la UI:**
- `if (estado.enviando)` → muestra **loader** en vez del botón.
- `if (!validarFormulario()) return` → evita guardar datos inválidos.
- `if (_estado.value.enviando) return` → evita alertas duplicadas por doble toque.
- `when (estado) { ACTIVA -> rojo; EN_PROCESO -> naranjo; RESUELTA -> verde }` → color del chip.
- `alerta.estado.siguiente() ?: return` → el botón de avanzar desaparece cuando está RESUELTA.
- `if (alertas.isEmpty())` → mensaje de lista vacía.

---

## 6️⃣ Animaciones

| API | Dónde | Qué aporta |
|---|---|---|
| `enterTransition` / `exitTransition` del NavHost | `AppZaror.kt` | Fade + deslizamiento al cambiar de pantalla: orientación espacial. |
| `AnimatedVisibility` | `BannerExito` | El banner de éxito entra deslizando: confirmación clara. |
| `animateContentSize` | `TarjetaAlerta`, formulario | Al expandir la tarjeta (foto) o aparecer errores, el tamaño cambia suave. |
| `animateColorAsState` | `ChipEstado` | El color del estado cambia gradualmente: se nota el cambio. |
| `rememberInfiniteTransition` + `scale` | `BotonPanico` | "Latido" del botón de emergencia: llama la atención en una app de seguridad. |
| `CircularProgressIndicator` | `ContenidoVecino` | Loader mientras se guarda/envía. |

---

## 7️⃣ Persistencia local (Room / SQLite)

| Término | Definición | Archivo |
|---|---|---|
| **SQLite** | Base de datos en un archivo del teléfono (`alarmas_zaror.db`). | — |
| **Room** | Capa sobre SQLite: valida el SQL al compilar y evita código repetitivo. | `data/local/` |
| **`@Entity`** | Clase = tabla, propiedad = columna. `@PrimaryKey(autoGenerate = true)`. | `AlertaEntity` |
| **`@Dao`** | Interfaz con las operaciones. | `AlertaDao` |
| **`@Insert`** | INSERT; devuelve el id generado. | `insertar()` |
| **`@Query`** | SELECT/UPDATE/DELETE escrito a mano. | `observarAlertas`, `obtenerPorId`, `actualizarEstado`, `marcarSincronizada`, `eliminar` |
| **`suspend`** | La operación corre en segundo plano (no congela la pantalla). | DAO |
| **`@Database`** | Une entidades y DAO; `version = 2`. | `AppDatabase` |
| **Singleton** | Una sola conexión para toda la app (`@Volatile` + `synchronized`). | `AppDatabase.obtener()` |
| **`fallbackToDestructiveMigration`** | Si cambia el esquema, recrea las tablas (aceptable en desarrollo). | `AppDatabase` |

**CRUD → dónde se ve en la app**
| Operación | Acción en pantalla | Cadena |
|---|---|---|
| Insertar | EMITIR ALERTA | `emitirAlerta()` → `registrarAlerta()` → `dao.insertar()` |
| Recuperar | Historial (se llena solo) | `dao.observarAlertas()` → Flow → StateFlow → LazyColumn |
| Actualizar | Botón "En camino / Resuelta" | `avanzarEstado()` → `cambiarEstado()` → `dao.actualizarEstado()` |
| Eliminar | Detalle → Eliminar | `eliminarAlerta()` → `dao.eliminar()` |

**Demostración de persistencia activa:** crear alerta → cerrar la app (deslizar en recientes) → abrir → sigue ahí. Extra: *App Inspection → Database Inspector* en Android Studio muestra la tabla `alertas_local` en vivo.

---

## 8️⃣ Recursos nativos

| Recurso | Permiso | Cómo se gestiona | Archivo |
|---|---|---|---|
| **Cámara** | `CAMERA` (peligroso) | `checkSelfPermission` → si no está, `RequestPermission`; luego `TakePicturePreview` devuelve un `Bitmap` → se guarda como JPG. | `PantallaVecino.kt` |
| **Galería** | Ninguno | `GetContent("image/*")`: el sistema entrega solo la imagen elegida (más seguro). | `PantallaVecino.kt` |
| **GPS** | `ACCESS_FINE_LOCATION` + `ACCESS_COARSE_LOCATION` | `RequestMultiplePermissions` (Android 12 exige ambos), `FusedLocationProviderClient.getCurrentLocation`; si falla, ubicación referencial. | `PantallaVecino.kt` |
| **Llamada** | Ninguno | `Intent.ACTION_DIAL` abre el marcador (el usuario confirma; `CALL_PHONE` no es necesario). | `PantallaVecino.kt` |
| **Notificaciones** | `POST_NOTIFICATIONS` (Android 13+) | Se pide al abrir; canal `IMPORTANCE_HIGH`; si no hay permiso, no se muestra (no se cae). | `NotificacionesManager.kt`, `MainActivity.kt` |
| **Almacenamiento interno** | Ninguno | `filesDir/evidencias/`: privado de la app. En SQLite solo va la **ruta**. | `AlmacenFotos.kt` |
| **Internet** | `INTERNET` (normal) | Retrofit; HTTP permitido por `network_security_config.xml`. | Manifest |

| Término | Definición |
|---|---|
| **Permiso peligroso / en tiempo de ejecución** | Se declara en el Manifest **y** se pide al usuario mientras usa la app. |
| **`rememberLauncherForActivityResult`** | Forma moderna de abrir cámara/galería/permisos y recibir el resultado en Compose. |
| **`ActivityResultContracts`** | Contratos listos: `TakePicturePreview`, `GetContent`, `RequestPermission`, `RequestMultiplePermissions`. |
| **Ajuste de presentación** | La foto se reduce a 640 px máx. (`escalaProporcional`), se muestra con `ContentScale.Crop`, `clip(RoundedCornerShape(12.dp))` y borde del color primario. |
| **Medidas de seguridad** | Pedir permiso solo al usarlo, manejar el "denegado" con Toast, `try/catch SecurityException`, fotos privadas, galería sin permiso. |

---

## 9️⃣ Modificación en tiempo real (ensayar sin IA)

| Lo que puede pedir el profesor | Dónde tocar | Ejemplo |
|---|---|---|
| **Nueva validación** | `ValidadorAlerta.validarDescripcion` | Agregar antes del `else`: `limpio.contains("http") -> "No se permiten enlaces"` |
| **Nuevo campo en el formulario** (ej. teléfono) | 1) `FormularioAlerta`: `val telefono: String = ""` 2) ViewModel: `fun onTelefonoChange(t: String) { _estado.update { it.copy(formulario = it.formulario.copy(telefono = t)) } }` 3) `AccionesVecino`: `val onTelefono: (String) -> Unit = {}` 4) `ContenidoVecino`: otro `CampoValidado(..., tipoTeclado = KeyboardType.Phone)` | Para guardarlo: agregar columna a `AlertaEntity`, `Alerta`, mappers y subir `version = 3`. |
| **Nuevo tipo de incidente** | `TipoIncidente` | `VIOLENCIA("Violencia")` → aparece solo en la grilla de chips. |
| **Nuevo Composable** | `ui/componentes/Componentes.kt` | `@Composable fun ContadorActivas(n: Int) { Text("Activas: $n") }` y usarlo en `PantallaDirectiva`. |
| **Nueva animación** | Cualquier Composable | `val alfa by animateFloatAsState(if (visible) 1f else 0f, label = "alfa")` + `Modifier.alpha(alfa)`. |
| **Nuevo estado** | `AlertaUiState` | `val filtro: EstadoAlerta? = null` + `fun filtrar(e)` en ViewModel + `alertas.filter {}` en la pantalla. |
| **Nueva pantalla** | `Rutas` + `AppZaror` | `const val ACERCA = "acerca"` y `composable(Rutas.ACERCA) { PantallaAcerca() }`. |
| **Nueva consulta SQL** | `AlertaDao` | `@Query("SELECT COUNT(*) FROM alertas_local WHERE estado = :e") suspend fun contar(e: String): Int` |

Después de cada cambio: escribir o ajustar su test y correr `./gradlew testDebugUnitTest`.

---

## Herramientas colaborativas y Git (IE 2.3.2)

| Término | Qué es | En este repo |
|---|---|---|
| **Repositorio** | Carpeta con historial de cambios. | `github.com/BvsehOne/Proyecto_DSY1105_AlarmasZaror` |
| **`main`** | Rama estable: lo que se entrega/defiende. | `main` |
| **`develop`** | Rama de integración del equipo. | `develop` |
| **`feature/...`** | Rama por funcionalidad o integrante. | `feature/ui-vecino-angelo`, `feature/sensores-gps-marcelo`, `feature/ep3-persistencia-aws-kover` |
| **commit** | Foto de los cambios con mensaje (`feat(room): ...`). | Convención *Conventional Commits*. |
| **Pull Request / merge** | Pedir revisión e integrar una rama en otra. | PR #1 ya existe (GPS de Marcelo). |
| **Trello** | Tablero Kanban (Por hacer / En curso / Hecho) con tarjetas por integrante. | Mostrar en la defensa. |

Flujo: `feature/*` → PR → `develop` → probado → PR → `main`.

---

## Pruebas y cobertura (Kover)

| Término | Definición |
|---|---|
| **Prueba unitaria** | Verifica una pieza aislada en la JVM (sin emulador). `src/test/`. |
| **Prueba instrumentada** | Corre en el emulador (UI Compose). `src/androidTest/`. |
| **Fake** | Implementación falsa de una dependencia (`FakeAlertaDao`, `FakeApiService`). |
| **Robolectric** | Simula Android en la JVM: permite probar Room real, archivos y notificaciones. |
| **MockWebServer** | Servidor HTTP falso para probar Retrofit sin AWS. |
| **`runTest` / `TestDispatcher`** | Ejecutar corrutinas de forma controlada en pruebas. |
| **Kover** | Plugin de JetBrains que mide qué porcentaje del código ejecutan las pruebas. |
| **Class %** | Clases con al menos una línea ejecutada. |
| **Method %** | Funciones ejecutadas al menos una vez. |
| **Line %** | Líneas ejecutadas. |
| **Branch %** | Caminos de cada `if`/`when`/`?:` probados (el `true` y el `false`). El más exigente. |
| **Instruction %** | Instrucciones de bytecode ejecutadas. |
| **`koverVerify`** | Falla el build si la cobertura baja del 80 %. |

## Backend AWS

| Término | Qué es | Dónde |
|---|---|---|
| **Spring Boot** | Framework para crear la API REST en Kotlin/Java. | `backend/` |
| **`@RestController` / `@GetMapping` / `@PostMapping`** | Clase y métodos que responden URLs. | `Controladores.kt` |
| **`@Service`** | Lógica de negocio del servidor. | `Servicios.kt` |
| **JPA / `JpaRepository`** | Mapea clases a tablas MySQL y genera el SQL. | `Entidades.kt`, `Repositorios.kt` |
| **`JsonNode`** | JSON de forma libre: así `/api/eventos` acepta **cualquier dato**. | `EventoController` |
| **EC2** | Máquina virtual en AWS donde corre el backend. | Puerto 8080 |
| **RDS** | Base de datos administrada (MySQL 8). | Puerto 3306 |
| **Security Group** | Firewall de AWS; `0.0.0.0/0` = desde cualquier IP. | `sg-zaror-backend`, `sg-zaror-db` |
| **Endpoint** | Dirección DNS de la base RDS. | `zaror.env → DB_URL` |
| **systemd** | Mantiene el backend corriendo y lo reinicia. | `deploy/alarmas-zaror.service` |
| **Elastic IP** | IP pública fija. | Paso 5 de la guía |
| **H2** | Base en memoria para probar el backend sin AWS. | Perfil por defecto |
