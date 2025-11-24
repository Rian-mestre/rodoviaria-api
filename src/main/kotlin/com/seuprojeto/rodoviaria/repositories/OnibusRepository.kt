package com.seuprojeto.rodoviaria.repositories

import com.seuprojeto.rodoviaria.models.Onibus
import org.springframework.data.jpa.repository.JpaRepository

interface OnibusRepository : JpaRepository<Onibus, Long>
