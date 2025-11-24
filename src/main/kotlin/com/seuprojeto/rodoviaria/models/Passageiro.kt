package com.seuprojeto.rodoviaria.models

import jakarta.persistence.*

@Entity
@Table(name = "passageiros")
data class Passageiro(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    var nome: String = "",

    @Column(unique = true)
    var email: String = "",

    var senha: String = ""
)
