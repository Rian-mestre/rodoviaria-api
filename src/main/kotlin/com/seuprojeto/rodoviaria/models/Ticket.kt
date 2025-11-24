package com.seuprojeto.rodoviaria.models

import jakarta.persistence.*

@Entity
@Table(name = "tickets")
class Ticket(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @ManyToOne
    var passageiro: Passageiro? = null,

    @ManyToOne
    var paradaInicial: Parada? = null,

    @ManyToOne
    var paradaFinal: Parada? = null,

    @ManyToOne
    var horarioParada: HorarioParada? = null,

    @ManyToOne
    var onibus: Onibus? = null,

    var assentoNumero: Int? = null,

    var status: String = "CONFIRMADO"
)
