package com.seuprojeto.rodoviaria.controllers

import com.seuprojeto.rodoviaria.repositories.ParadaRepository
import com.seuprojeto.rodoviaria.repositories.TicketRepository
import com.seuprojeto.rodoviaria.services.TicketService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/tickets")
class TicketController(
    private val service: TicketService,
    private val ticketRepo: TicketRepository,
    private val paradaRepo: ParadaRepository
) {

    @PostMapping("/comprar")
    fun comprar(@RequestBody body: Map<String, String>): ResponseEntity<Any> {

        val passageiroId = body["passageiroId"]?.toLongOrNull()
            ?: return ResponseEntity.badRequest().body(mapOf("erro" to "passageiroId"))

        val horarioParadaId = body["horarioParadaId"]?.toLongOrNull()
            ?: return ResponseEntity.badRequest().body(mapOf("erro" to "horarioParadaId"))

        val paradaDestinoId = body["paradaDestinoId"]?.toLongOrNull()
            ?: return ResponseEntity.badRequest().body(mapOf("erro" to "paradaDestinoId"))

        val paradaDestino = paradaRepo.findById(paradaDestinoId).orElse(null)
            ?: return ResponseEntity.badRequest().body(mapOf("erro" to "parada destino inválida"))

        return try {
            val ticket = service.comprarTicket(passageiroId, horarioParadaId, paradaDestino)
            ResponseEntity.ok(ticket)
        } catch (ex: Exception) {
            ResponseEntity.status(409).body(mapOf("erro" to ex.message))
        }
    }

    @GetMapping("/passageiro/{id}")
    fun ticketsDoPassageiro(@PathVariable id: Long) =
        ResponseEntity.ok(ticketRepo.findByPassageiroId(id))

    @GetMapping("/onibus/{id}")
    fun ticketsDoOnibus(@PathVariable id: Long) =
        ResponseEntity.ok(ticketRepo.findByHorarioParadaOnibusId(id))
}
