package com.seuprojeto.rodoviaria.services

import com.seuprojeto.rodoviaria.models.Ticket
import com.seuprojeto.rodoviaria.models.Parada
import com.seuprojeto.rodoviaria.repositories.HorarioParadaRepository
import com.seuprojeto.rodoviaria.repositories.OnibusRepository
import com.seuprojeto.rodoviaria.repositories.PassageiroRepository
import com.seuprojeto.rodoviaria.repositories.TicketRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TicketService(
    private val ticketRepo: TicketRepository,
    private val horarioRepo: HorarioParadaRepository,
    private val onibusRepo: OnibusRepository,
    private val passageiroRepo: PassageiroRepository
) {

    @Transactional
    fun comprarTicket(passageiroId: Long, horarioParadaId: Long, paradaDestino: Parada): Ticket {
        val passageiro = passageiroRepo.findById(passageiroId).orElseThrow { RuntimeException("Passageiro não encontrado") }
        val horario = horarioRepo.findByIdForUpdate(horarioParadaId) ?: throw RuntimeException("Horário não encontrado")
        val onibus = horario.onibus ?: throw RuntimeException("Ônibus não vinculado ao horário")

        val ocupados = ticketRepo.countByHorarioParadaIdAndStatus(horarioParadaId, "CONFIRMADO")
        if (ocupados >= onibus.capacidade) throw RuntimeException("Sem assentos disponíveis")

        val assento = (ocupados + 1).toInt()
        val ticket = Ticket(
            passageiro = passageiro,
            paradaInicial = horario.parada,
            paradaFinal = paradaDestino,
            horarioParada = horario,
            onibus = onibus,
            assentoNumero = assento,
            status = "CONFIRMADO"
        )
        return ticketRepo.save(ticket)
    }
}
