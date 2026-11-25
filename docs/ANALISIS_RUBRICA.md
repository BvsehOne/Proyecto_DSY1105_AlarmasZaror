# Análisis del proyecto frente a la rúbrica EP3 (DSY1105)

**Proyecto:** Alarmas Comunitarias Población Zaror (`FastCatalog_GrupoX`)
**Rama con los cambios:** `feature/ep3-persistencia-aws-kover`

> Regla crítica de la pauta: si la app no se ejecuta en la defensa, todos los ítems posteriores al error valen 0. Y si un recurso que está en el código no funciona en la app, todo lo asociado vale 0. Por eso lo primero es compilar y probar en el laboratorio (ver "Pendientes" al final).

---

## 1. Qué faltaba (estado del ZIP original)

| # | Problema encontrado | Impacto en la rúbrica | Gravedad |
|---|---|---|---|
| 1 | **Room nunca se usaba.** `AppDatabase` no se construía en ninguna parte; el repositorio guardaba en una `mutableListOf` en memoria. Al cerrar la app se perdía todo. | IE 2.3.1 (18 %): no se puede "ejecutar una funcionalidad que muestre persistencia activa". | Crítica |
| 2 | **Room configurado con `annotationProcessor`.** En Kotlin no genera código (`AppDatabase_Impl`) → si se hubiera usado, la app se caía al iniciar. | Igual que el anterior. | Crítica |
| 3 | **No había State/StateFlow.** Se usaba `LiveData` + `mutableStateOf` sueltos. | Ítem 5 pide explícitamente State / StateFlow (IE 2.2.2). | Alta |
| 4 | **No había navegación real.** Las "pantallas" eran un `when(rol)` dentro de un solo Composable. | Ítem 3 "navegación entre pantallas" (IE 2.1.2). | Alta |
| 5 | **Todo en un archivo** `MainActivity.kt` de 974 líneas (pantallas, mapa, tarjetas). | IE 2.2.1 (22 %) y 2.3.2: modularidad y organización. | Alta |
| 6 | **Foto como `Bitmap` dentro del modelo.** No se puede guardar en SQLite ni enviar por Gson. | Ítems 7 y 8. | Media |
| 7 | **Retrofit enviaba el modelo con `Bitmap`** → Gson falla. Además nunca se llamaba a la API. | Integración con backend / AWS. | Media |
| 8 | **Sin galería ni notificaciones reales.** `NotificacionesManager` solo creaba el canal; faltaba el permiso `POST_NOTIFICATIONS` (Android 13+). | IE 2.4.1 / 2.4.2. | Media |
| 9 | **GPS con `lastLocation`** (en emulador casi siempre es `null`) y solo pedía FINE (Android 12 exige FINE + COARSE). | IE 2.4.2 (12 %). | Media |
| 10 | **HTTP bloqueado:** Android 9+ no permite `http://` sin `network_security_config`. Conectar a EC2 habría fallado. | Despliegue AWS. | Media |
| 11 | **Pruebas mínimas:** 2 tests del ViewModel + el `ExampleUnitTest`. Sin Kover. | Requisito de cobertura ≥ 80 %. | Alta |
| 12 | **No existía el backend** en el ZIP (el commit habla de "microservicio" pero no está) ni base de datos en la nube. | Requisito AWS. | Alta |
| 13 | `proguard-rules.pro` referenciado pero inexistente; `colors.xml` y tema con `DarkActionBar`; nombre "FastCatalog GrupoX". | Detalles de presentación. | Baja |

---

## 2. Qué se hizo, ítem por ítem de la defensa

| Ítem defensa | Indicador | Cómo queda cubierto ahora | Dónde mostrarlo |
|---|---|---|---|
| 1️⃣ Entorno | — | `compileSdk 36`, Java 17, KSP para Room, `gradle.properties` con la URL del backend. | `app/build.gradle.kts`, `gradle.properties` |
| 2️⃣ Arquitectura MVVM | IE 2.3.2 (7 %) | Paquetes `modelo/`, `validacion/`, `data/local`, `data/remote`, `repositorio/`, `viewmodel/`, `ui/pantallas`, `ui/componentes`, `navegacion/`, `di/`, `util/`. | Árbol del proyecto |
| 3️⃣ Diseño y navegación | IE 2.1.2 (7 %) | `NavHost` con 4 rutas (`vecino`, `directiva`, `encargado`, `detalle/{idAlerta}`), `NavigationBar` M3, `TopAppBar` con botón volver y badge de pendientes, `Snackbar`. | `ui/AppZaror.kt` |
| 4️⃣ Formularios | IE 2.1.1 (20 %) | `ValidadorAlerta` (6 reglas), validación en tiempo real después del primer intento, ícono de error / ícono de OK, mensaje bajo el campo, contador 0/200. | `validacion/ValidadorAlerta.kt`, `ui/componentes/Componentes.kt → CampoValidado` |
| 5️⃣ Estado | IE 2.2.2 (7 %) | `MutableStateFlow<AlertaUiState>` en el ViewModel, `collectAsStateWithLifecycle()` en la UI, Flow de Room → StateFlow. | `viewmodel/AlertaViewModel.kt` |
| 6️⃣ Animaciones | IE 2.2.1 | Transiciones de NavHost (fade + slide), `AnimatedVisibility` (banner), `animateContentSize` (tarjetas), `animateColorAsState` (chip de estado), `rememberInfiniteTransition` (latido del botón de pánico), `CircularProgressIndicator` (loader). | `Componentes.kt`, `AppZaror.kt` |
| 7️⃣ Persistencia | IE 2.3.1 (18 %) | Room **real**: CRUD completo (`insertar`, `observarAlertas`, `obtenerPorId`, `actualizarEstado`, `marcarSincronizada`, `eliminar`). Cerrar la app y volver a abrir → las alertas siguen. | `data/local/*`, `repositorio/RepositorioAlarma.kt` |
| 8️⃣ Recursos nativos | IE 2.4.1 (7 %) + 2.4.2 (12 %) | Cámara (permiso en tiempo de ejecución), Galería, GPS (FINE+COARSE, `getCurrentLocation`), llamada (`ACTION_DIAL`), notificaciones (permiso Android 13). Foto escalada a 640 px, recortada (`ContentScale.Crop`) con bordes redondeados. | `ui/pantallas/PantallaVecino.kt`, `util/AlmacenFotos.kt`, `util/NotificacionesManager.kt` |
| 9️⃣ Modificación en vivo | IE 2.2.1 (22 %) + 2.1.1 | La lógica está separada en piezas pequeñas: agregar una validación = 1 línea en `ValidadorAlerta` + 1 test. Ver guía de ensayo en `docs/GLOSARIO.md` §9. | — |
| Extra: AWS | — | Backend Spring Boot + MySQL RDS + panel web en tiempo real + endpoint `/api/eventos` que acepta **cualquier JSON**. | `backend/`, `docs/GUIA_AWS.md` |
| Extra: Pruebas | — | ~110 pruebas unitarias en la app + ~17 de integración en el backend, Kover con regla ≥ 80 % de líneas y ramas. | `docs/PRUEBAS_KOVER.md` |

---

## 3. Pendientes que SOLO ustedes pueden hacer (antes de la defensa)

1. **Compilar y correr en Android Studio del laboratorio.** Los cambios se escribieron sin poder compilar aquí (el entorno no tiene Android SDK ni acceso a Maven). Si Gradle reclama una versión, acepten la sugerencia de Android Studio (sección "Problemas comunes" en `docs/PRUEBAS_KOVER.md`).
2. **Ejecutar `./gradlew koverHtmlReport`** y abrir el reporte. Si alguna prueba falla, corregirla antes de mostrarlo.
3. **Clave de Google Maps** en `local.properties` (`MAPS_API_KEY=...`). Sin clave el mapa aparece gris; todo lo demás funciona, pero el profesor podría considerarlo "recurso no funcional".
4. **Desplegar en AWS** (`docs/GUIA_AWS.md`) y poner la IP en `gradle.properties` → `zaror.apiBaseUrl`.
5. **Evidencia colaborativa (IE 2.3.2):** hacer *Pull Request* de esta rama a `develop` y luego a `main` en GitHub; tener el tablero Trello con tarjetas por integrante.
6. **Ensayar el ítem 9** (modificación en vivo) con los ejercicios del glosario: sin IA en la defensa.
7. Cambiar `Profe2026!` en `backend/deploy/base_datos.sql` y compartir esa clave solo con el profesor.

## 4. Riesgos conocidos

| Riesgo | Mitigación |
|---|---|
| Versiones de AGP 9.4 / KSP / Kover no coinciden en el PC del laboratorio | `libs.versions.toml` centraliza las versiones: cambiar ahí. |
| AWS Academy apaga el laboratorio a las 4 h → cambia la IP pública | Usar **IP elástica** (paso 5 de la guía) o actualizar `zaror.apiBaseUrl` antes de la defensa. |
| Sin internet en la sala | La app es *offline-first*: guarda en SQLite y muestra "📱 Solo local"; luego se sincroniza con el botón ⟳. |
| Robolectric descarga ~150 MB la primera vez que corre las pruebas | Correr las pruebas una vez en casa antes de la defensa. |
