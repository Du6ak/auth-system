package com.du6ak.emailservice.listener

import com.du6ak.emailservice.dto.EmailEvent
import com.du6ak.emailservice.service.EmailService
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class EmailEventListener(
    private val emailService: EmailService
) {

    @RabbitListener(queues = ["email.verification.queue"])
    fun handleVerificationEmail(event: EmailEvent) {
        println("Получили запрос на подтверждение почты ${event.email}")
        emailService.processEmailEvent(event)
    }

    @RabbitListener(queues = ["email.password-reset.queue"])
    fun handlePasswordResetEmail(event: EmailEvent) {
        println("Получили запрос на смену пароля для почты ${event.email}}")
        emailService.processEmailEvent(event)
    }
}