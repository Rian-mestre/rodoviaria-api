package com.seuprojeto.rodoviaria.controllers

import com.seuprojeto.rodoviaria.models.Passageiro
import com.seuprojeto.rodoviaria.repositories.PassageiroRepository
import com.seuprojeto.rodoviaria.services.PasswordService
import com.seuprojeto.rodoviaria.security.JwtTokenProvider
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/passageiros")
class PassageiroController(
    private val repo: PassageiroRepository,
    private val passwordService: PasswordService,
    private val jwt: JwtTokenProvider
) {

    @PostMapping("/register")
    fun register(@RequestBody p: Passageiro): ResponseEntity<Any> {

        if (repo.findByEmail(p.email) != null)
            return ResponseEntity.status(409).body(mapOf("erro" to "Email já cadastrado"))

        p.senha = passwordService.hash(p.senha)
        val saved = repo.save(p)

        val token = jwt.createToken(saved.email, listOf("ROLE_PASSENGER"))

        return ResponseEntity.ok(
            mapOf(
                "user" to saved.copy(senha = ""),  // copy funcionando!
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
            ?: return ResponseEntity.status(404).body(mapOf("erro" to "Passageiro não encontrado"))

        return if (passwordService.matches(senha, user.senha)) {

            val token = jwt.createToken(user.email, listOf("ROLE_PASSENGER"))

            ResponseEntity.ok(
                mapOf(
                    "user" to user.copy(senha = ""),  // copy funcionando aqui também!
                    "token" to token
                )
            )

        } else {
            ResponseEntity.status(401).body(mapOf("erro" to "Senha inválida"))
        }
    }
}
