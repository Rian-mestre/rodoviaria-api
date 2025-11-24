package com.seuprojeto.rodoviaria.mappers

import com.seuprojeto.rodoviaria.dto.*
import com.seuprojeto.rodoviaria.models.Viagem

object ViagemMapper {

    fun toDTO(v: Viagem): ViagemDTO {

        val p1 = ParadaDTO(
            id = v.paradaInicial!!.id,
            nome = v.paradaInicial!!.nome,
            rua = v.paradaInicial!!.rua,
            endereco = v.paradaInicial!!.endereco,
            latitude = v.paradaInicial!!.latitude,
            longitude = v.paradaInicial!!.longitude
        )

        val p2 = ParadaDTO(
            id = v.paradaFinal!!.id,
            nome = v.paradaFinal!!.nome,
            rua = v.paradaFinal!!.rua,
            endereco = v.paradaFinal!!.endereco,
            latitude = v.paradaFinal!!.latitude,
            longitude = v.paradaFinal!!.longitude
        )

        val m = v.motorista?.let {
            MotoristaDTO(
                id = it.id,
                nome = it.nome,
                email = it.email
            )
        }

        return ViagemDTO(
            id = v.id,
            status = v.status,
            paradaInicial = p1,
            paradaFinal = p2,
            motorista = m
        )
    }
}
