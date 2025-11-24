package com.seuprojeto.rodoviaria.models

import jakarta.persistence.*

@Entity
class Viagem(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @ManyToOne
    var paradaInicial: Parada? = null,

    @ManyToOne
    var paradaFinal: Parada? = null,

    @ManyToOne
    var motorista: Motorista? = null,

    var status: String = "disponivel"
)
