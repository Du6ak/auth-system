package com.du6ak.authservice.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UserRegisterRequest(
    @field:Email("Invalid email format")
    @field:NotBlank("Email is required")
    val email: String,

    @field:NotBlank("Password is required")
    @field:Size(min = 6, message = "Password must be at least 6 characters")
    val pass: String
)

data class UserLoginRequest(
    @field:Email(message = "Invalid email format")
    @field:NotBlank(message = "Email is required")
    val email: String,

    @field:NotBlank(message = "Password is required")
    val password: String
)

data class ForgotPasswordRequest(
    @field:Email(message = "Invalid email format")
    @field:NotBlank(message = "Email is required")
    val email: String
)

data class ResetPasswordRequest(
    @field:NotBlank(message = "Token is required")
    val token: String,

    @field:NotBlank(message = "New password is required")
    @field:Size(min = 6, message = "Password must be at least 6 characters")
    val newPassword: String
)

data class UserResponse(
    val id: Long,
    val email: String,
    val isVerified: Boolean
)

data class LoginResponse(
    val accessToken: String,
    val tokenType: String = "Bearer"
)

data class MessageResponse(
    val message: String
)

data class EmailEvent(
    val email: String,
    val token: String,
    val type: EmailEventType
)

enum class EmailEventType {
    VERIFICATION,
    PASSWORD_RESET
}
