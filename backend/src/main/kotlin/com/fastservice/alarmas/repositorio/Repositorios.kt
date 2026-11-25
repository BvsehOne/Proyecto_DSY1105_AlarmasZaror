package com.fastservice.alarmas.repositorio

import com.fastservice.alarmas.modelo.AlertaRegistro
import com.fastservice.alarmas.modelo.EventoRegistro
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

/** Spring Data JPA genera el SQL (INSERT/SELECT/UPDATE/DELETE) automáticamente. */
interface AlertaRepository : JpaRepository<AlertaRegistro, Long> {
    fun findAllByOrderByIdDesc(): List<AlertaRegistro>
    fun countByEstado(estado: String): Long
}

interface EventoRepository : JpaRepository<EventoRegistro, Long> {
    fun findAllByOrderByIdDesc(pagina: Pageable): List<EventoRegistro>
}
