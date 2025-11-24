package com.seuprojeto.rodoviaria.repositories

import com.seuprojeto.rodoviaria.models.Ticket
import org.springframework.data.jpa.repository.JpaRepository

interface TicketRepository : JpaRepository<Ticket, Long> {
    fun countByHorarioParadaIdAndStatus(horarioParadaId: Long, status: String = "CONFIRMADO"): Long
    fun findByPassageiroId(passageiroId: Long): List<Ticket>
    fun findByHorarioParadaOnibusId(onibusId: Long): List<Ticket>
}
