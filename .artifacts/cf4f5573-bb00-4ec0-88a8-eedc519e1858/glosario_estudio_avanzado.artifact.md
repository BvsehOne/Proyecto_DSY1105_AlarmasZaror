# 📖 Glosario Técnico Avanzado y Guía de Estudio Rápido
**Asignatura:** DSY1105 - Desarrollo de Aplicaciones Móviles (Duoc UC)
**Proyecto:** App de Alarmas Comunitarias Zaror
**Grupo 2 (Defensa Hoy 19:15 hrs):** Nicolás Aceitón, Jordan Olivares, Angelo Olivares, Marcelo Pincheira

---

## 🔤 1. Glosario de Conceptos Clave (Preguntas de Definición del Profe)

1. **Jetpack Compose:**
   *¿Qué es?* Es el framework de UI nativo moderno de Google basado en Kotlin.
   *¿Cómo funciona?* Utiliza funciones `@Composable` declarativas. En lugar de modificar vistas manualmente con `findViewById`, defines cómo se ve la pantalla según el estado. Cuando el estado cambia, Compose recalcula y redibuja (recompone) la interfaz automáticamente.

2. **Patrón MVVM (Model - View - ViewModel):**
   *¿Qué es?* Un patrón de arquitectura que separa las responsabilidades de la app en 3 capas:
   - **Model:** Datos y entidades (`Alerta.kt`).
   - **View:** Interfaz gráfica (`MainActivity.kt` en Compose).
   - **ViewModel:** Lógica de negocio y estados (`AlertaViewModel.kt`). Sobrevive a giros de pantalla.

3. **LiveData y `observeAsState()`:**
   *¿Qué es?* Un contenedor de datos observable que respeta el ciclo de vida de Android.
   *¿Cómo se usa?* En Compose, la función `observeAsState()` convierte el `LiveData` del ViewModel en un estado de lectura para que la pantalla se entere al instante cuando la lista de alertas cambia.

4. **Room Database (SQLite):**
   *¿Qué es?* Una librería de persistencia local que provee una capa de abstracción sobre SQLite.
   *Sus anotaciones clave:*
   - `@Entity`: Marca una clase como tabla en la base de datos local.
   - `@Dao`: Interfaz con las operaciones SQL (`@Insert`, `@Query`).
   - `@Database`: Clase abstracta que unifica las entidades y expone el DAO.

5. **Retrofit & API REST:**
   *¿Qué es?* Un cliente HTTP seguro para Android y Java desarrollado por Square. Permite conectar la app móvil con microservicios en la nube mediante peticiones asíncronas (`suspend fun` con Coroutines).

6. **Inyección de Dependencias / ViewModel:**
   *¿Qué es?* La forma en que instanciamos el ViewModel en la Activity utilizando la función `val viewModel: AlertaViewModel by viewModels()`, permitiendo que el sistema gestione su ciclo de vida automáticamente.

7. **Pruebas Unitarias (Unit Testing):**
   *¿Qué es?* Pruebas automáticas escritas en JUnit para validar reglas de negocio aisladas (como la validación de formularios en el ViewModel) sin necesidad de emulador.

8. **Recursos Nativos (Cámara y GPS):**
   *¿Qué es?* Uso del hardware físico del teléfono mediante permisos en tiempo real (`Runtime Permissions`) y launchers de actividad (`rememberLauncherForActivityResult`).

---

## 🎯 2. Preguntas Frecuentes y Respuestas Exactas para el Profesor

- **Q: "¿Por qué usaron Jetpack Compose en lugar de XML?"**
  *R:* "Porque reduce el código boilerplate, permite una UI declarativa basada en estados y facilita la mantenibilidad y adaptabilidad a diferentes tamaños de pantalla."

- **Q: "¿Cómo se comunican la Vista y el ViewModel?"**
  *R:* "Mediante enlace unidireccional de datos (UDF). La vista observa el `LiveData` del ViewModel y le envía eventos de usuario (como clics de botones) para que el ViewModel procese la lógica."

- **Q: "¿Cómo funciona la validación desacoplada?"**
  *R:* "La vista no toma decisiones de validación. Al presionar el botón, se invoca `viewModel.validarFormulario()`. Si hay errores, se actualizan las variables de estado de error y la UI las refleja visualmente."

- **Q: "¿Cómo se probó el proyecto?"**
  *R:* "Implementamos pruebas unitarias con JUnit en `AlertaViewModelTest.kt`, respaldadas por `InstantTaskExecutorRule` para validar la lógica del ViewModel de forma síncrona."
