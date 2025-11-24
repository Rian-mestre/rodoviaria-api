package com.seuprojeto.rodoviaria.services

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service

@Service
class PasswordService {
    private val encoder = BCryptPasswordEncoder()
    fun hash(raw: String) = encoder.encode(raw)
    fun matches(raw: String, hash: String) = encoder.matches(raw, hash)
}
