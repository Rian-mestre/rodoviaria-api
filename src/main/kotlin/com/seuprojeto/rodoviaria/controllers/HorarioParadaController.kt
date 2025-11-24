package com.seuprojeto.rodoviaria.controllers

import com.seuprojeto.rodoviaria.models.HorarioParada
import com.seuprojeto.rodoviaria.repositories.HorarioParadaRepository
import com.seuprojeto.rodoviaria.repositories.OnibusRepository
import com.seuprojeto.rodoviaria.repositories.ParadaRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.time.LocalTime

@RestController
@RequestMapping("/api/horarios")
class HorarioParadaController(
    private val repo: HorarioParadaRepository,
    private val onibusRepo: OnibusRepository,
    private val paradaRepo: ParadaRepository
) {

    @PostMapping
    fun criar(@RequestBody body: Map<String, String>): ResponseEntity<Any> {
        val onibusId = body["onibusId"]?.toLongOrNull() ?: return ResponseEntity.badRequest().body(mapOf("erro" to "onibusId"))
        val paradaId = body["paradaId"]?.toLongOrNull() ?: return ResponseEntity.badRequest().body(mapOf("erro" to "paradaId"))
        val data = body["data"]?.let { LocalDate.parse(it) }
        val horario = body["horario"]?.let { LocalTime.parse(it) }

        val onibus = onibusRepo.findById(onibusId).orElse(null) ?: return ResponseEntity.badRequest().body(mapOf("erro" to "onibus inválido"))
        val parada = paradaRepo.findById(paradaId).orElse(null) ?: return ResponseEntity.badRequest().body(mapOf("erro" to "parada inválida"))

        val hp = HorarioParada(parada = parada, onibus = onibus, data = data, horario = horario)
        return ResponseEntity.ok(repo.save(hp))
    }

    @GetMapping("/parada/{paradaId}")
    fun listarPorParada(@PathVariable paradaId: Long) = ResponseEntity.ok(repo.findByParadaId(paradaId))
}
