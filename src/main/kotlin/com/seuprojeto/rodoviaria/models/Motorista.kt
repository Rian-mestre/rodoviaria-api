package com.seuprojeto.rodoviaria.models

import jakarta.persistence.*

@Entity
data class Motorista(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    val nome: String = "",

    @Column(unique = true)
    val email: String = "",

    var senha: String = ""
)
