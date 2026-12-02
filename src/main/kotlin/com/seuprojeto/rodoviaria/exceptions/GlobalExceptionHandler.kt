package com.seuprojeto.rodoviaria.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import java.time.format.DateTimeParseException

/**
 * Converte exceções comuns em respostas JSON com o status HTTP correto,
 * em vez de um erro 500 genérico.
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    // Lançada pelo orElseThrow() quando um id não existe no banco
    @ExceptionHandler(NoSuchElementException::class)
    fun naoEncontrado(): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(mapOf("erro" to "Recurso não encontrado"))

    @ExceptionHandler(
        HttpMessageNotReadableException::class,
        MethodArgumentTypeMismatchException::class,
        DateTimeParseException::class
    )
    fun requisicaoInvalida(): ResponseEntity<Map<String, String>> =
        ResponseEntity.badRequest().body(mapOf("erro" to "Requisição inválida: verifique os campos enviados"))
}
