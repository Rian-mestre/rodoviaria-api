package com.seuprojeto.rodoviaria.models

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalTime

@Entity
@Table(name = "horarios_parada")
class HorarioParada(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @ManyToOne
    var parada: Parada? = null,

    @ManyToOne
    var onibus: Onibus? = null,

    var data: LocalDate? = null,
    var horario: LocalTime? = null
)
