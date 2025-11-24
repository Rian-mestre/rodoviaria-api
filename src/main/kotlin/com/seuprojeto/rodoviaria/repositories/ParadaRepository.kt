package com.seuprojeto.rodoviaria.repositories

import com.seuprojeto.rodoviaria.models.Parada
import org.springframework.data.jpa.repository.JpaRepository

interface ParadaRepository : JpaRepository<Parada, Long> {
    fun findByRuaContainingIgnoreCase(rua: String): List<Parada>
}
