package com.du6ak.authservice.service

import com.du6ak.authservice.dto.EmailEvent
import com.du6ak.authservice.dto.EmailEventType
import com.du6ak.authservice.dto.ForgotPasswordRequest
import com.du6ak.authservice.dto.LoginResponse
import com.du6ak.authservice.dto.ResetPasswordRequest
import com.du6ak.authservice.dto.UserLoginRequest
import com.du6ak.authservice.dto.UserRegisterRequest
import com.du6ak.authservice.dto.UserResponse
import com.du6ak.authservice.entity.User
import com.du6ak.authservice.repository.UserRepository
import com.du6ak.authservice.security.JwtTokenProvider
import com.du6ak.authservice.security.PasswordEncoder
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider,
    private val rabbitTemplate: RabbitTemplate
) {

    @Value("\${base.url:https://test.com}")
    private lateinit var baseUrl: String

    fun register(request: UserRegisterRequest): UserResponse {
        if (userRepository.existsUserByEmail(request.email)) {
            throw IllegalArgumentException("${request.email} уже используется!")
        }
        val user = User(
            email = request.email,
            passHash = passwordEncoder.encode(request.pass)
        )
        val savedUser = userRepository.save(user)
        val verificationToken = jwtTokenProvider.generateVerificationToken(savedUser.id)
        val emailEvent = EmailEvent(
            email = savedUser.email,
            token = verificationToken,
            type = EmailEventType.VERIFICATION
        )
        rabbitTemplate.convertAndSend("email-exchange", "email.verification", emailEvent)
        return UserResponse(
            id = savedUser.id,
            email = savedUser.email,
            isVerified = savedUser.isVerified
        )
    }

    fun login(request: UserLoginRequest): LoginResponse {
        val user = userRepository.findUserByEmail(request.email)
        if (user == null) {
            throw IllegalArgumentException("Неверные учетные данные")
        }
        if (!passwordEncoder.verify(request.password, user.passHash)) {
            throw IllegalArgumentException("Неверные учетные данные")
        }
        if (!user.isVerified) {
            throw IllegalArgumentException("Email не подтверждён")
        }
        val token = jwtTokenProvider.generateAccessToken(user.id, user.email)
        return LoginResponse(accessToken = token)
    }

    fun forgotPassword(request: ForgotPasswordRequest) {
        val user = userRepository.findUserByEmail(request.email)
        if (user != null) {
            val resetToken = jwtTokenProvider.generatePasswordResetToken(user.id)
            val emailEvent = EmailEvent(
                email = user.email,
                token = resetToken,
                type = EmailEventType.PASSWORD_RESET
            )

            rabbitTemplate.convertAndSend("email-exchange", "email.password-reset", emailEvent)
        }
    }

    fun resetPassword(request: ResetPasswordRequest) {
        val userId = jwtTokenProvider.validateToken(request.token, "password_reset")
            ?: throw IllegalArgumentException("Invalid or expired token")

        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found") }


        user.passHash = passwordEncoder.encode(request.newPassword)

        userRepository.save(user)
    }

    fun verifyEmail(token: String) {
        val userId = jwtTokenProvider.validateToken(token, "verification")
            ?: throw IllegalArgumentException("Invalid or expired token")

        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found") }

        user.isVerified = true
        userRepository.save(user)
    }
}