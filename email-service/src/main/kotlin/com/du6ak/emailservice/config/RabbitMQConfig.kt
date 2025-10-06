package com.du6ak.emailservice.config

import org.springframework.amqp.rabbit.annotation.EnableRabbit
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.annotation.EnableTransactionManagement

@Configuration
@EnableRabbit
@EnableTransactionManagement
class RabbitMQConfig {
}