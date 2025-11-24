package com.seuprojeto.rodoviaria.controllers

import com.seuprojeto.rodoviaria.models.Onibus
import com.seuprojeto.rodoviaria.repositories.OnibusRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/onibus")
class OnibusController(private val repo: OnibusRepository) {

    @PostMapping
    fun criar(@RequestBody o: Onibus): ResponseEntity<Any> =
        ResponseEntity.ok(repo.save(o))

    @GetMapping
    fun listar(): ResponseEntity<Any> =
        ResponseEntity.ok(repo.findAll())

    @GetMapping("/{id}")
    fun buscar(@PathVariable id: Long): ResponseEntity<Any> =
        repo.findById(id)
            .map { ResponseEntity.ok(it as Any) }
            .orElse(ResponseEntity.notFound().build())

    @PutMapping("/{id}")
    fun atualizar(@PathVariable id: Long, @RequestBody o: Onibus): ResponseEntity<Any> =
        repo.findById(id).map {
            it.placa = o.placa
            it.modelo = o.modelo
            it.capacidade = o.capacidade
            ResponseEntity.ok(repo.save(it) as Any)
        }.orElse(ResponseEntity.notFound().build())

    @DeleteMapping("/{id}")
    fun deletar(@PathVariable id: Long): ResponseEntity<Any> {
        return if (repo.existsById(id)) {
            repo.deleteById(id)
            ResponseEntity.ok(mapOf("status" to "apagado"))
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
