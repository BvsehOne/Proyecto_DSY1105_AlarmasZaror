import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    id("org.jetbrains.kotlin.plugin.compose")
    alias(libs.plugins.ksp)
    alias(libs.plugins.kover)
}

// ---------------------------------------------------------------------------------
// Configuración externa (no se sube la API KEY de Maps a GitHub):
//  - gradle.properties  -> zaror.apiBaseUrl   (URL pública del backend en AWS EC2)
//  - local.properties   -> MAPS_API_KEY       (clave de Google Maps, opcional)
// ---------------------------------------------------------------------------------
val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
val apiBaseUrl: String = (findProperty("zaror.apiBaseUrl") as String?) ?: "http://10.0.2.2:8080/"
val mapsApiKey: String = propiedadesLocales.getProperty("MAPS_API_KEY") ?: "TU_API_KEY_AQUI"

android {
    namespace = "com.fastservice.fastcatalog_grupox"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.fastservice.fastcatalog_grupox"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "2.0-EP3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // URL del backend (EC2) disponible en código como BuildConfig.API_BASE_URL
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        // Clave de Google Maps inyectada en el AndroidManifest
        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey
    }

    signingConfigs {
        create("release") {
            storeFile = file("fastcatalog_llave.jks")
            storePassword = "password123"
            keyAlias = "mialias"
            keyPassword = "password123"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests {
            // Necesario para Robolectric (pruebas de Room, archivos y notificaciones en la JVM)
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }
}

configurations.all {
    exclude(group = "com.intellij", module = "annotations")
}

dependencies {
    // AndroidX básico
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation("com.google.android.gms:play-services-location:21.1.0")

    // Room Database (SQLite) — el compilador se ejecuta con KSP
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Retrofit & Gson (consumo de la API REST desplegada en AWS)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)

    // Google Maps Compose
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.maps.android:maps-compose:4.3.0")

    // Compose y Activity
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation(platform("androidx.compose:compose-bom:2024.02.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // Navegación entre pantallas (NavHost)
    implementation(libs.androidx.navigation.compose)

    // MVVM en Compose (ViewModel + StateFlow)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // ---------------- Pruebas unitarias (JVM) medidas con Kover ----------------
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.androidx.arch.core.testing)

    // ---------------- Pruebas instrumentadas de UI (emulador) ----------------
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.02.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// ---------------------------------------------------------------------------------
// KOVER: cobertura de pruebas.
//   ./gradlew koverHtmlReportDebug   -> app/build/reports/kover/htmlDebug/index.html
//   ./gradlew koverVerifyDebug       -> falla si la cobertura baja del 80 %
// Se excluye solo código que NO escribimos o que no corre en la JVM:
//   - código generado (Room *_Impl, BuildConfig, ComposableSingletons)
//   - capa visual Compose (paquete ui): se prueba con pruebas instrumentadas (androidTest)
// ---------------------------------------------------------------------------------
kover {
    reports {
        filters {
            excludes {
                classes(
                    "*.BuildConfig",
                    "*_Impl",
                    "*_Impl\$*",
                    "*.ComposableSingletons*",
                )
                packages("com.fastservice.fastcatalog_grupox.ui")
                annotatedBy("androidx.compose.runtime.Composable")
            }
        }
        total {
            verify {
                rule("Cobertura de líneas >= 80%") {
                    minBound(80, kotlinx.kover.gradle.plugin.dsl.CoverageUnit.LINE)
                }
                rule("Cobertura de ramas (branch) >= 80%") {
                    minBound(80, kotlinx.kover.gradle.plugin.dsl.CoverageUnit.BRANCH)
                }
            }
        }
    }
}
