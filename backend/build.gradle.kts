plugins {
    kotlin("jvm") version "2.1.20"
    kotlin("plugin.spring") version "2.1.20"
    kotlin("plugin.jpa") version "2.1.20"
    id("org.springframework.boot") version "3.4.5"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.jetbrains.kotlinx.kover") version "0.9.8"
}

group = "com.fastservice"
version = "1.0.0"

java {
    toolchain { languageVersion = JavaLanguageVersion.of(17) }
}

repositories { mavenCentral() }

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    runtimeOnly("com.mysql:mysql-connector-j")   // AWS RDS MySQL (producción)
    runtimeOnly("com.h2database:h2")             // base en memoria (local y pruebas)

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    compilerOptions { freeCompilerArgs.addAll("-Xjsr305=strict") }
}

tasks.withType<Test> { useJUnitPlatform() }

// El JAR ejecutable queda en build/libs/alarmas-zaror.jar
tasks.bootJar { archiveFileName.set("alarmas-zaror.jar") }
tasks.jar { enabled = false }

// Kover: ./gradlew koverHtmlReport  -> build/reports/kover/html/index.html
kover {
    reports {
        filters {
            excludes { classes("com.fastservice.alarmas.AlarmasApplicationKt") }
        }
        total {
            verify {
                rule("Líneas >= 80%") { minBound(80, kotlinx.kover.gradle.plugin.dsl.CoverageUnit.LINE) }
                rule("Ramas >= 80%") { minBound(80, kotlinx.kover.gradle.plugin.dsl.CoverageUnit.BRANCH) }
            }
        }
    }
}
