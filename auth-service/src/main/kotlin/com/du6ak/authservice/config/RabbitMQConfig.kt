package com.du6ak.authservice.config

import org.springframework.amqp.core.*
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMQConfig {

    @Bean
    fun emailExchange(): DirectExchange {
        return DirectExchange("email-exchange")
    }

    @Bean
    fun verificationQueue(): Queue {
        return Queue("email.verification.queue", true)
    }

    @Bean
    fun passwordResetQueue(): Queue {
        return Queue("email.password-reset.queue", true)
    }

    @Bean
    fun verificationBinding(): Binding {
        return BindingBuilder.bind(verificationQueue())
            .to(emailExchange())
            .with("email.verification")
    }

    @Bean
    fun passwordResetBinding(): Binding {
        return BindingBuilder.bind(passwordResetQueue())
            .to(emailExchange())
            .with("email.password-reset")
    }
}