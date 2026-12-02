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

        return ResponseEntity.ok(mapOf("user" to saved, "token" to token))
    }

    @PostMapping("/login")
    fun login(@RequestBody body: Map<String, String>): ResponseEntity<Any> {

        val email = body["email"]
            ?: return ResponseEntity.badRequest().body(mapOf("erro" to "Email é obrigatório"))

        val senha = body["senha"]
            ?: return ResponseEntity.badRequest().body(mapOf("erro" to "Senha é obrigatória"))

        // Mesma resposta para email inexistente e senha errada, para não revelar quais emails existem
        val user = repo.findByEmail(email)
        if (user == null || !passwordService.matches(senha, user.senha))
            return ResponseEntity.status(401).body(mapOf("erro" to "Email ou senha inválidos"))

        val token = jwt.createToken(user.email, listOf("ROLE_DRIVER"))

        return ResponseEntity.ok(mapOf("user" to user, "token" to token))
    }
}
