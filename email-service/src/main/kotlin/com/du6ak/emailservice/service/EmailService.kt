package com.du6ak.emailservice.service

import com.du6ak.emailservice.dto.EmailEvent
import com.du6ak.emailservice.dto.EmailEventType
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.stereotype.Service
import org.thymeleaf.TemplateEngine
import org.thymeleaf.context.Context

@Service
class EmailService(
    private val templateEngine: TemplateEngine
) {
    private val mailSender = JavaMailSenderImpl()

    @Value("\${spring.mail.username}")
    private lateinit var fromEmail: String

    @Value("\${base.url:https://your-domain.com}")
    private lateinit var baseUrl: String

    fun sendVerificationEmail(event: EmailEvent) {
        val verificationUrl = "$baseUrl/auth/verify-email?token=${event.token}"

        val context = Context().apply {
            setVariable("verificationUrl", verificationUrl)
            setVariable("email", event.email)
        }

        val htmlContent = templateEngine.process("email-verification", context)

        sendEmail(event.email, "Verify your email address", htmlContent)
    }

    fun sendPasswordResetEmail(event: EmailEvent) {
        val resetUrl = "$baseUrl/auth/reset-password?token=${event.token}"

        val context = Context().apply {
            setVariable("resetUrl", resetUrl)
            setVariable("email", event.email)
        }

        val htmlContent = templateEngine.process("password-reset", context)

        sendEmail(event.email, "Password Reset Request", htmlContent)
    }

    private fun sendEmail(to: String, subject: String, htmlContent: String) {
        try {
            val message = mailSender.createMimeMessage()
            val helper = MimeMessageHelper(message, true, "UTF-8")

            helper.setFrom(fromEmail)
            helper.setTo(to)
            helper.setSubject(subject)
            helper.setText(htmlContent, true)

            mailSender.send(message)
            println("Email sent successfully to $to")
        } catch (e: Exception) {
            println("Failed to send email to $to: ${e.message}")
            throw e
        }
    }

    fun processEmailEvent(event: EmailEvent) {
        when (event.type) {
            EmailEventType.VERIFICATION -> sendVerificationEmail(event)
            EmailEventType.PASSWORD_RESET -> sendPasswordResetEmail(event)
        }
    }
}