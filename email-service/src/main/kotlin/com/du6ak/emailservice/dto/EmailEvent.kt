package com.du6ak.emailservice.dto

data class EmailEvent(
    val email: String,
    val token: String,
    val type: EmailEventType
)

enum class EmailEventType {
    VERIFICATION,
    PASSWORD_RESET
}