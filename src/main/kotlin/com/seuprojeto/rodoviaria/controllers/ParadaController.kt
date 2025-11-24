package com.seuprojeto.rodoviaria.controllers

import com.seuprojeto.rodoviaria.mappers.ParadaMapper
import com.seuprojeto.rodoviaria.models.Parada
import com.seuprojeto.rodoviaria.repositories.ParadaRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/paradas")
class ParadaController(private val repo: ParadaRepository) {

    @PostMapping
    fun criar(@RequestBody p: Parada): ResponseEntity<Any> {
        val saved = repo.save(p)
        return ResponseEntity.ok(ParadaMapper.toDTO(saved))
    }

    @GetMapping
    fun listar(): ResponseEntity<Any> {
        val listaDTO = repo.findAll().map { ParadaMapper.toDTO(it) }
        return ResponseEntity.ok(listaDTO)
    }

    @GetMapping("/buscar")
    fun buscarPorRua(@RequestParam rua: String): ResponseEntity<Any> {
        val listaDTO = repo.findByRuaContainingIgnoreCase(rua).map { ParadaMapper.toDTO(it) }
        return ResponseEntity.ok(listaDTO)
    }

    @PutMapping("/{id}")
    fun editar(@PathVariable id: Long, @RequestBody body: Parada): ResponseEntity<Any> {
        val paradaOpt = repo.findById(id)

        if (paradaOpt.isEmpty) {
            return ResponseEntity.notFound().build()
        }

        val parada = paradaOpt.get()
        parada.nome = body.nome
        parada.rua = body.rua
        parada.endereco = body.endereco
        parada.latitude = body.latitude
        parada.longitude = body.longitude

        val saved = repo.save(parada)

        return ResponseEntity.ok(ParadaMapper.toDTO(saved))
    }

    @DeleteMapping("/{id}")
    fun excluir(@PathVariable id: Long): ResponseEntity<Any> {
        return if (repo.existsById(id)) {
            repo.deleteById(id)
            ResponseEntity.ok(mapOf("mensagem" to "Parada removida com sucesso"))
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
