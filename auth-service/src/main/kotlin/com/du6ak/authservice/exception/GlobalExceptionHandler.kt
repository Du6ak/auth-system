package com.du6ak.authservice.exception

import com.du6ak.authservice.dto.MessageResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleBadRequest(ex: IllegalArgumentException) =
        ResponseEntity.badRequest().body(MessageResponse(ex.message ?: "Bad request"))

    @ExceptionHandler(Exception::class)
    fun handleInternalError(ex: Exception) =
        ResponseEntity.internalServerError().body(MessageResponse(ex.message ?: "Internal server error"))
}