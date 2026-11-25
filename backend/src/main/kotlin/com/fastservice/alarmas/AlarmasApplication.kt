package com.fastservice.alarmas

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Microservicio de Alarmas Zaror (Spring Boot + Kotlin).
 * Recibe alertas y eventos de la app Android y los guarda en MySQL (AWS RDS).
 * El panel web en "/" muestra todo en tiempo real.
 */
@SpringBootApplication
class AlarmasApplication

fun main(args: Array<String>) {
    runApplication<AlarmasApplication>(*args)
}
