package com.du6ak.authservice.security

import at.favre.lib.crypto.bcrypt.BCrypt
import org.springframework.stereotype.Component

@Component
class PasswordEncoder {
    private val bCrypt = BCrypt.withDefaults()

    fun encode(pass: String) =
        bCrypt.hashToString(12, pass.toCharArray())!!

    fun verify(pass: String, hashPass: String) =
        BCrypt.verifyer().verify(pass.toCharArray(), hashPass).verified
}