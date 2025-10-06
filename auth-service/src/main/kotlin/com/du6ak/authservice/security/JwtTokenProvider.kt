package com.du6ak.authservice.security

import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtTokenProvider {

    @Value("\${jwt.secret:default-secret}")
    private val jwtSecret: String = ""

    @Value("\${jwt.expiration:86400}")
    private val jwtExpiration: Long = 86400

    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(jwtSecret.padEnd(64, '0').toByteArray())
    }

    fun generateAccessToken(userId: Long, email: String): String {
        val now = Date()
        val expirationDate = Date(now.time + jwtExpiration * 1000)

        return Jwts.builder()
            .setSubject(email)
            .claim("userId", userId)
            .claim("type", "access")
            .setIssuedAt(now)
            .setExpiration(expirationDate)
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    fun generateVerificationToken(userId: Long): String {
        val now = Date()
        val expiryDate = Date(now.time + 24 * 60 * 60 * 1000)

        return Jwts.builder()
            .claim("userId", userId)
            .claim("type", "verification")
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    fun generatePasswordResetToken(userId: Long): String {
        val now = Date()
        val expiryDate = Date(now.time + 60 * 60 * 1000) // 1 hour

        return Jwts.builder()
            .claim("userId", userId)
            .claim("type", "password_reset")
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    fun validateToken(token: String, expectedType: String): Long? {
        return try {
            val claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .body

            if (claims.get("type", String::class.java) != expectedType) {
                return null
            }

            claims.get("userId", Long::class.java)
        } catch (ex: JwtException) {
            println(ex.message)
            null
        }
    }

    fun getEmailFromToken(token: String): String? {
        return try {
            val claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .body

            claims.subject
        } catch (ex: JwtException) {
            println(ex.message)
            null
        }
    }

}