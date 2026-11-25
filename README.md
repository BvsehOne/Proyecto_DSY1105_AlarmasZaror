# 🚨 Alarmas Comunitarias - Población Zaror
**Asignatura:** DSY1105 - Desarrollo de Aplicaciones Móviles (Duoc UC) · **Evaluación Parcial 3**
**Integrantes:** Angelo Olivares · Marcelo Pincheira · Nicolas Aceiton · Jordan Olivares

App Android (Kotlin + Jetpack Compose + Material 3) para la Junta de Vecinos de la Población Zaror (Cerrillos, 12 cuadras, 425 viviendas): botón de pánico, formulario validado, foto de evidencia, GPS, mapa, llamada a emergencias, notificaciones, persistencia SQLite (Room) y sincronización con un backend en **AWS** (EC2 + RDS MySQL) con panel web en tiempo real.

## Documentación
| Documento | Contenido |
|---|---|
| [`docs/ANALISIS_RUBRICA.md`](docs/ANALISIS_RUBRICA.md) | Qué faltaba, qué se hizo por ítem de la rúbrica y pendientes |
| [`docs/GUIA_AWS.md`](docs/GUIA_AWS.md) | Despliegue paso a paso en AWS (EC2 + RDS + panel del profesor) |
| [`docs/GLOSARIO.md`](docs/GLOSARIO.md) | Glosario por ítem y cómo se conecta cada componente |
| [`docs/PRUEBAS_KOVER.md`](docs/PRUEBAS_KOVER.md) | Cómo correr las pruebas y el reporte de cobertura (≥ 80 %) |

## Arquitectura (MVVM)
```
app/src/main/java/com/fastservice/fastcatalog_grupox/
├── modelo/        Alerta, EstadoAlerta, Rol, TipoIncidente, FallaSistema
├── validacion/    ValidadorAlerta (reglas del formulario)
├── data/
│   ├── local/     AlertaEntity, AlertaDao, AppDatabase (Room / SQLite)
│   ├── remote/    ApiService, RetrofitClient, DTOs (API en AWS)
│   └── AlertaMapper.kt
├── repositorio/   RepositorioAlarma (offline-first + sincronización)
├── viewmodel/     AlertaViewModel + AlertaUiState (StateFlow)
├── navegacion/    Rutas del NavHost
├── di/            ContenedorApp (inyección de dependencias manual)
├── util/          AlmacenFotos, NotificacionesManager, FormatoUtil
└── ui/            MainActivity, AppZaror (NavHost), pantallas/, componentes/, theme/
backend/           Spring Boot + MySQL + panel web (desplegado en EC2)
```

## Ejecutar
1. Abrir la carpeta en **Android Studio** y sincronizar Gradle.
2. (Opcional) `local.properties` → `MAPS_API_KEY=tu_clave` para ver el mapa.
3. `gradle.properties` → `zaror.apiBaseUrl=http://IP_EC2:8080/` (o `http://10.0.2.2:8080/` con el backend en el PC: `cd backend && ./gradlew bootRun`).
4. Run ▶ en emulador o dispositivo.

## Pruebas
```bash
./gradlew testDebugUnitTest koverHtmlReport koverVerify   # app
cd backend && ./gradlew test koverHtmlReport koverVerify   # backend
```

## Ramas
`main` (estable) ← `develop` (integración) ← `feature/*` (una por funcionalidad/integrante).
