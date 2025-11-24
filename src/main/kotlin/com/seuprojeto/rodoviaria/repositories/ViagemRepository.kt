package com.seuprojeto.rodoviaria.repositories

import com.seuprojeto.rodoviaria.models.Viagem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface ViagemRepository : JpaRepository<Viagem, Long> {

    fun findByStatus(status: String): List<Viagem>

    @Query("""
        SELECT v FROM Viagem v
        WHERE LOWER(v.paradaInicial.nome) LIKE LOWER(CONCAT('%', :origem, '%'))
        AND LOWER(v.paradaFinal.nome) LIKE LOWER(CONCAT('%', :destino, '%'))
    """)
    fun buscarPorTrecho(origem: String, destino: String): List<Viagem>
}
