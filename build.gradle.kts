// Archivo de build raíz: declara los plugins que usan los módulos (apply false = solo se declaran aquí).
plugins {
    alias(libs.plugins.android.application) apply false
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false
    // KSP: genera el código de Room (reemplaza a annotationProcessor, que no funciona con Kotlin)
    alias(libs.plugins.ksp) apply false
    // Kover: cobertura de pruebas unitarias (reporte HTML/XML para el profesor)
    alias(libs.plugins.kover) apply false
}
