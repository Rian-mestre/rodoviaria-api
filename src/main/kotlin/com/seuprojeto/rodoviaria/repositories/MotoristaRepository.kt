package com.seuprojeto.rodoviaria.repositories

import com.seuprojeto.rodoviaria.models.Motorista
import org.springframework.data.jpa.repository.JpaRepository

interface MotoristaRepository : JpaRepository<Motorista, Long> {
    fun findByEmail(email: String): Motorista?
}
