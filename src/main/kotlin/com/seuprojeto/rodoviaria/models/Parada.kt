package com.seuprojeto.rodoviaria.models

import jakarta.persistence.*

@Entity
@Table(name = "paradas")
class Parada(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,
    var nome: String = "",
    var rua: String = "",
    var endereco: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0
)
