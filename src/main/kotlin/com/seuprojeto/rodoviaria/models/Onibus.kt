package com.seuprojeto.rodoviaria.models

import jakarta.persistence.*

@Entity
@Table(name = "onibus")
class Onibus(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,
    var placa: String = "",
    var modelo: String = "",
    var capacidade: Int = 50
)
