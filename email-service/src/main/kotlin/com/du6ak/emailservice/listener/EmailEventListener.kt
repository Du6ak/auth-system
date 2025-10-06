package com.du6ak.emailservice.listener

import com.du6ak.emailservice.dto.EmailEvent
import com.du6ak.emailservice.service.EmailService
import org.springframework.amqp.AmqpRejectAndDontRequeueException
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class EmailEventListener(
    private val emailService: EmailService
) {

    @RabbitListener(queues = ["email.verification.queue"])
    @Transactional
    fun handleVerificationEmail(event: EmailEvent) {
        try {
            println("Получен запрос подтверждения по электронной почте для: ${event.email}")
            emailService.processEmailEvent(event)
        } catch (e: Exception) {
            println("Ошибка отправки подтверждения на ${event.email}: ${e.message}")
            throw AmqpRejectAndDontRequeueException("Ошибка отправки сообщения", e)
        }}

    @RabbitListener(queues = ["email.password-reset.queue"])
    @Transactional
    fun handlePasswordResetEmail(event: EmailEvent) {
        try {
            println("Получен запрос на смену пароля для почты ${event.email}}")
            emailService.processEmailEvent(event)
        } catch (e: Exception) {
            println("Не удалось обработать письмо сброса пароля для ${event.email}: ${e.message}")
            throw AmqpRejectAndDontRequeueException("Failed to process email", e)
        }
    }
}