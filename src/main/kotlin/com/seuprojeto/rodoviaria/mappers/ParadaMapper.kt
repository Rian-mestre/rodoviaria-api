package com.seuprojeto.rodoviaria.mappers

import com.seuprojeto.rodoviaria.dto.ParadaDTO
import com.seuprojeto.rodoviaria.models.Parada

object ParadaMapper {
    fun toDTO(p: Parada) = ParadaDTO(
        id = p.id,
        nome = p.nome,
        rua = p.rua,
        endereco = p.endereco,
        latitude = p.latitude,
        longitude = p.longitude
    )
}
