package com.taehan.momsitter.users.domain.component

import com.fasterxml.jackson.databind.ObjectMapper
import com.taehan.momsitter.users.domain.constant.TokenValidationResult
import com.taehan.momsitter.users.domain.model.RefreshToken
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.RefreshTokenRepository
import io.jsonwebtoken.*
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.security.KeyFactory
import java.security.PrivateKey
import java.security.PublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.time.LocalDateTime
import java.util.*

@Component
@Transactional
class TokenProviderImpl(
    private val refreshTokenRepository: RefreshTokenRepository
) : TokenProvider {

    private val log = LoggerFactory.getLogger(TokenProviderImpl::class.java)
    
    private lateinit var privateKey: PrivateKey
    private lateinit var publicKey: PublicKey
    
    private val accessTokenExpiration = 30L * 60L * 1000L // 30분
    private val mapper = ObjectMapper()

    @PostConstruct
    fun init() {
        privateKey = loadPrivateKey()
        publicKey = loadPublicKey()
    }

    // Access Token 관련 구현
    override fun createAccessToken(user: User): String {
        val claims = mutableMapOf<String, Any>()
        claims["sub"] = user.loginId
        claims["userId"] = user.id
        claims["customerType"] = user.customerType
        
        val now = Date()
        
        return Jwts.builder()
            .claims(claims)
            .issuedAt(now)
            .expiration(Date(now.time + accessTokenExpiration))
            .signWith(privateKey, SignatureAlgorithm.RS256)
            .compact()
    }

    override fun validateAccessToken(token: String): TokenValidationResult {
        return try {
            Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token)
            TokenValidationResult.VALID
        } catch (e: ExpiredJwtException) {
            TokenValidationResult.EXPIRED
        } catch (e: Exception) {
            log.error("Token validation failed", e)
            TokenValidationResult.INVALID
        }
    }

    override fun getUserFromAccessToken(token: String): User {
        val claims = Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).body
        val userId = claims["userId"].toString().toLong()
        val loginId = claims["sub"].toString()
        val customerType = claims["customerType"].toString()
        
        return User(
            name = "",
            birthDate = "",
            gender = "",
            loginId = loginId,
            password = "",
            email = "",
            customerType = customerType
        )
    }

    // Refresh Token 관련 구현
    override fun generateRefreshToken(user: User, deviceId: String): String {
        val token = UUID.randomUUID().toString()
        val expiresAt = LocalDateTime.now().plusDays(7)
        
        // 기존 토큰 삭제
        refreshTokenRepository.deleteByUserIdAndDeviceId(user.id, deviceId)
        
        // 새 토큰 생성
        val refreshToken = RefreshToken(
            userId = user.id,
            deviceId = deviceId,
            refreshToken = token,
            expiresAt = expiresAt
        )
        
        refreshTokenRepository.save(refreshToken)
        return token
    }

    override fun validateRefreshToken(token: String): Boolean {
        val refreshToken = refreshTokenRepository.findByRefreshToken(token)
        return refreshToken != null && refreshToken.expiresAt.isAfter(LocalDateTime.now())
    }

    override fun isRefreshTokenExpired(token: String): Boolean {
        val refreshToken = refreshTokenRepository.findByRefreshToken(token)
            ?: return true
        return refreshToken.expiresAt.isBefore(LocalDateTime.now())
    }

    override fun extendRefreshToken(token: String): Boolean {
        val refreshToken = refreshTokenRepository.findByRefreshToken(token)
            ?: return false
            
        if (refreshToken.expiresAt.isBefore(LocalDateTime.now())) {
            return false
        }
        
        refreshToken.expiresAt = LocalDateTime.now().plusDays(7)
        refreshTokenRepository.save(refreshToken)
        return true
    }

    override fun revokeRefreshToken(token: String) {
        refreshTokenRepository.deleteByRefreshToken(token)
    }

    override fun revokeAllUserTokens(userId: Long) {
        refreshTokenRepository.deleteByUserId(userId)
    }

    override fun getUserIdFromRefreshToken(token: String): Long? {
        val refreshToken = refreshTokenRepository.findByRefreshToken(token)
        return if (refreshToken != null && refreshToken.expiresAt.isAfter(LocalDateTime.now())) {
            refreshToken.userId
        } else null
    }

    // 비공개 메서드
    private fun loadPrivateKey(): PrivateKey {
        val resource = ClassPathResource("keys/private.pem")
        val keyContent = resource.inputStream.bufferedReader().use { it.readText() }
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replace("\n", "")
            .replace("\r", "")
        
        val decodedKey = Base64.getDecoder().decode(keyContent)
        val keySpec = PKCS8EncodedKeySpec(decodedKey)
        val keyFactory = KeyFactory.getInstance("RSA")
        return keyFactory.generatePrivate(keySpec)
    }

    private fun loadPublicKey(): PublicKey {
        val resource = ClassPathResource("keys/public.pem")
        val keyContent = resource.inputStream.bufferedReader().use { it.readText() }
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("\n", "")
            .replace("\r", "")
        
        val decodedKey = Base64.getDecoder().decode(keyContent)
        val keySpec = X509EncodedKeySpec(decodedKey)
        val keyFactory = KeyFactory.getInstance("RSA")
        return keyFactory.generatePublic(keySpec)
    }
}