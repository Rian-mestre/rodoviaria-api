package com.seuprojeto.rodoviaria.dto

data class ParadaDTO(
    val id: Long?,
    val nome: String,
    val rua: String,
    val endereco: String?,
    val latitude: Double,
    val longitude: Double
)
