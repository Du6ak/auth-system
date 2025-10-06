package com.du6ak.authservice.service

import com.du6ak.authservice.entity.User
import com.du6ak.authservice.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository
) {

    fun findByEmail(email: String) =
        userRepository.findUserByEmail(email)

    fun existsByEmail(email: String) =
        userRepository.existsUserByEmail(email)

    fun save(user: User) =
        userRepository.save(user)

    fun findById(userId: Long) =
        userRepository.findById(userId)
}