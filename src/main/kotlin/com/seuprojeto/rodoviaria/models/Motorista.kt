package com.seuprojeto.rodoviaria.models

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.*

@Entity
data class Motorista(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    val nome: String = "",

    @Column(unique = true)
    val email: String = "",

    // Recebida no cadastro, mas nunca devolvida nas respostas da API
    @get:JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    var senha: String = ""
)
