package com.seuprojeto.rodoviaria.controllers

import com.seuprojeto.rodoviaria.models.Motorista
import com.seuprojeto.rodoviaria.repositories.MotoristaRepository
import com.seuprojeto.rodoviaria.services.PasswordService
import com.seuprojeto.rodoviaria.security.JwtTokenProvider
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/motoristas")
class MotoristaController(
    private val repo: MotoristaRepository,
    private val passwordService: PasswordService,
    private val jwt: JwtTokenProvider
) {

    @PostMapping("/register")
    fun register(@RequestBody m: Motorista): ResponseEntity<Any> {

        if (repo.findByEmail(m.email) != null)
            return ResponseEntity.status(409).body(mapOf("erro" to "Email já cadastrado"))

        m.senha = passwordService.hash(m.senha)
        val saved = repo.save(m)

        val token = jwt.createToken(saved.email, listOf("ROLE_DRIVER"))

        return ResponseEntity.ok(
            mapOf(
                "user" to saved.copy(senha = ""),
                "token" to token
            )
        )
    }

    @PostMapping("/login")
    fun login(@RequestBody body: Map<String, String>): ResponseEntity<Any> {

        val email = body["email"]
            ?: return ResponseEntity.badRequest().body(mapOf("erro" to "email required"))

        val senha = body["senha"]
            ?: return ResponseEntity.badRequest().body(mapOf("erro" to "senha required"))

        val user = repo.findByEmail(email)
            ?: return ResponseEntity.status(404).body(mapOf("erro" to "Motorista não encontrado"))

        return if (passwordService.matches(senha, user.senha)) {

            val token = jwt.createToken(user.email, listOf("ROLE_DRIVER"))

            ResponseEntity.ok(
                mapOf(
                    "user" to user.copy(senha = ""),
                    "token" to token
                )
            )

        } else {
            ResponseEntity.status(401).body(mapOf("erro" to "Senha inválida"))
        }
    }

    @GetMapping("/{id}/tickets")
    fun ticketsDoMotorista(@PathVariable id: Long): ResponseEntity<Any> {
        return ResponseEntity.ok(
            mapOf("info" to "implemente consulta motorista->onibus->tickets conforme seu modelo")
        )
    }
}
