# Pruebas unitarias y reporte de cobertura Kover

## Ejecutar (terminal de Android Studio, en la raíz del proyecto)

| Qué | Comando (Windows: `gradlew.bat` o `.\gradlew`) | Resultado |
|---|---|---|
| Pruebas unitarias de la app | `./gradlew testDebugUnitTest` | `app/build/reports/tests/testDebugUnitTest/index.html` |
| **Reporte Kover HTML** | `./gradlew koverHtmlReport` | `app/build/reports/kover/html/index.html` |
| Reporte XML (para CI / Sonar) | `./gradlew koverXmlReport` | `app/build/reports/kover/report.xml` |
| Verificar mínimo 80 % (líneas y ramas) | `./gradlew koverVerify` | Falla si baja de 80 % |
| Pruebas de UI en el emulador | `./gradlew connectedDebugAndroidTest` | `app/build/reports/androidTests/` |
| Backend: pruebas + Kover | `cd backend` → `./gradlew test koverHtmlReport koverVerify` | `backend/build/reports/kover/html/index.html` |

También: clic derecho en `app/src/test` → **Run 'Tests in ...' with Coverage**.

> La primera ejecución descarga Robolectric (~150 MB por versión de Android). Háganlo antes de la defensa.

## Qué se prueba (app)

| Archivo de prueba | Clase probada | Tipo | Qué cubre |
|---|---|---|---|
| `modelo/ModeloTest` | `Alerta`, `EstadoAlerta`, `Rol`, `TipoIncidente`, `FallaSistema` | JVM | Ciclo de estados, conversiones, propiedades derivadas |
| `validacion/ValidadorAlertaTest` | `ValidadorAlerta` | JVM | Cada regla y cada combinación |
| `viewmodel/AlertaViewModelTest` | `AlertaViewModel`, `AlertaUiState`, `FormularioAlerta`, `Fabrica` | JVM + corrutinas | StateFlow, validación en vivo, CRUD, doble toque, sincronización |
| `repositorio/RepositorioAlarmaTest` | `RepositorioAlarma` | JVM + fakes | Offline-first, envío a AWS, fallos de red, cancelación |
| `data/AlertaMapperTest` | Mappers | JVM | Entity ↔ Modelo ↔ DTO |
| `data/remote/ApiServiceTest` | `ApiService`, `RetrofitClient`, DTOs | MockWebServer | Método HTTP, ruta y JSON de cada endpoint |
| `data/local/AlertaDaoTest` | `AlertaDao`, `AppDatabase` | Robolectric + Room real | CRUD SQLite y singleton |
| `util/AlmacenFotosTest` | `AlmacenFotos` | Robolectric | Guardar/escalar/cargar/Base64/borrar fotos |
| `util/NotificacionesManagerTest` | `NotificacionesManager` | Robolectric (API 34 y 24) | Canal y permiso POST_NOTIFICATIONS |
| `util/FormatoUtilTest` | `FormatoUtil` | JVM | Fechas y coordenadas |
| `navegacion/RutasTest` | `Rutas` | JVM | Rutas y argumentos |
| `di/ContenedorAppTest` | `ContenedorApp` | Robolectric + MockWebServer | Integración Room + Retrofit + foto |
| `androidTest/ui/PantallaVecinoUiTest` | Pantalla Vecino, TarjetaAlerta | Emulador (Compose) | Errores visibles, loader, clics |

## Qué mide Kover y por qué se excluye la capa `ui`

Kover mide **todas las clases de lógica**: `modelo`, `validacion`, `viewmodel`, `repositorio`, `data`, `navegacion`, `di`, `util`.

Se excluye (configurado en `app/build.gradle.kts`, bloque `kover {}`):
- **Código generado** que no escribimos: `AppDatabase_Impl`, `AlertaDao_Impl`, `BuildConfig`, `ComposableSingletons*`.
- **Paquete `ui` y funciones `@Composable`**: el compilador de Compose agrega ramas internas invisibles (`$changed`, `$default`) que ninguna prueba unitaria puede recorrer, lo que falsearía el porcentaje de ramas. La UI se verifica con pruebas instrumentadas (`androidTest`). Es la práctica recomendada.

Si el profesor pide ver todo sin filtros: comentar la línea `packages("com.fastservice.fastcatalog_grupox.ui")` y volver a generar el reporte (el porcentaje total bajará porque la UI solo la prueban los tests del emulador).

## Cómo leer el reporte HTML

Columnas: **Class, Method, Branch, Line, Instruction** (% y cubiertas/total). Clic en un paquete → clase → se ve el código coloreado: verde = ejecutado, amarillo = rama parcial, rojo = no ejecutado.

## Problemas comunes al compilar

| Error | Solución |
|---|---|
| `Plugin [id: 'com.google.devtools.ksp'] was not found` o versión incompatible | En `gradle/libs.versions.toml` cambiar `ksp` a la versión que sugiera Android Studio (2.3.x o superior). |
| `Plugin 'org.jetbrains.kotlinx.kover' ... not found` | Cambiar `kover` a la última 0.9.x. |
| `Failed to find target android-36` | Aceptar "Install missing SDK" o *SDK Manager → Android 16 (API 36)*. |
| `AppDatabase_Impl does not exist` | KSP no corrió: *Build → Clean Project* y *Rebuild*. |
| Pruebas Robolectric: `Unable to resolve artifact android-all` | Requiere internet la primera vez. |
| Pruebas con `GraphicsMode NATIVE` fallan en un PC raro | Quitar la anotación `@GraphicsMode` de `AlmacenFotosTest` y `ContenedorAppTest`. |
