package com.du6ak.authservice.service

import com.du6ak.authservice.entity.User
import com.du6ak.authservice.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository
) {

    @Transactional(readOnly = true)
    fun findByEmail(email: String) =
        userRepository.findUserByEmail(email)

    @Transactional(readOnly = true)
    fun existsByEmail(email: String) =
        userRepository.existsUserByEmail(email)

    fun save(user: User) =
        userRepository.save(user)

    @Transactional(readOnly = true)
    fun findById(userId: Long) =
        userRepository.findById(userId)

    fun deleteById(userId: Long) {
        userRepository.deleteById(userId)
    }
}