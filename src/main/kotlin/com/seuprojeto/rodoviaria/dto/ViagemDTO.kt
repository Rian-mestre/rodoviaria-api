package com.seuprojeto.rodoviaria.dto

data class ViagemDTO(
    val id: Long,
    val status: String,
    val paradaInicial: ParadaDTO,
    val paradaFinal: ParadaDTO,
    val motorista: MotoristaDTO?
)
