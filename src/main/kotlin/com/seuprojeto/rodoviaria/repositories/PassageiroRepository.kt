package com.seuprojeto.rodoviaria.repositories

import com.seuprojeto.rodoviaria.models.Passageiro
import org.springframework.data.jpa.repository.JpaRepository

interface PassageiroRepository : JpaRepository<Passageiro, Long> {
    fun findByEmail(email: String): Passageiro?
}
