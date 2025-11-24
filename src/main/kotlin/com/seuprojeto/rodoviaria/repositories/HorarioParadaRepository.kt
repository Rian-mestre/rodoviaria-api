package com.seuprojeto.rodoviaria.repositories

import com.seuprojeto.rodoviaria.models.HorarioParada
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import jakarta.persistence.LockModeType

interface HorarioParadaRepository : JpaRepository<HorarioParada, Long> {
    fun findByParadaId(paradaId: Long): List<HorarioParada>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from HorarioParada h where h.id = :id")
    fun findByIdForUpdate(@Param("id") id: Long): HorarioParada?
}
