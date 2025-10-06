package com.du6ak.authservice.controller

import com.du6ak.authservice.dto.ForgotPasswordRequest
import com.du6ak.authservice.dto.LoginResponse
import com.du6ak.authservice.dto.MessageResponse
import com.du6ak.authservice.dto.UserLoginRequest
import com.du6ak.authservice.dto.UserRegisterRequest
import com.du6ak.authservice.dto.UserResponse
import com.du6ak.authservice.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: UserRegisterRequest): ResponseEntity<UserResponse> {
        val user = authService.register(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(user)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: UserLoginRequest): ResponseEntity<LoginResponse> {
        val response = authService.login(request)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/forgot-password")
    fun forgotPassword(@Valid @RequestBody request: ForgotPasswordRequest): ResponseEntity<MessageResponse> {
        authService.forgotPassword(request)
        return ResponseEntity.ok(MessageResponse("Ссылка для сброса пароля была отправлена на ${request.email}"))
    }

    @PostMapping("/verify")
    fun verifyEmail(@RequestParam token: String): ResponseEntity<MessageResponse> {
        authService.verifyEmail(token)
        return ResponseEntity.ok(MessageResponse("Верификация прошла успешно"))
    }

    @GetMapping("/health")
    fun health() =
        ResponseEntity.ok(MessageResponse("auth-service сейчас работает"))
}