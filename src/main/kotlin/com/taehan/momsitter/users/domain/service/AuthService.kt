package com.taehan.momsitter.users.domain.service

import com.taehan.momsitter.users.domain.component.PasswordProvider
import com.taehan.momsitter.users.domain.component.TokenProvider
import com.taehan.momsitter.users.domain.constant.TokenValidationResult
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val tokenProvider: TokenProvider,
    private val passwordProvider: PasswordProvider
) {
    
    // 인증 관련 기능
    fun authenticateUser(loginId: String, password: String): User? {
        val user = userRepository.findByLoginId(loginId) ?: return null
        return if (passwordProvider.matches(password, user.password)) user else null
    }
    
    fun login(user: User, deviceId: String): Pair<String, String> {
        val accessToken = tokenProvider.createAccessToken(user)
        val refreshToken = tokenProvider.generateRefreshToken(user, deviceId)
        return Pair(accessToken, refreshToken)
    }
    
    fun logout(refreshToken: String?) {
        refreshToken?.let {
            tokenProvider.revokeRefreshToken(it)
        }
    }
    
    fun logoutAllDevices(userId: Long) {
        tokenProvider.revokeAllUserTokens(userId)
    }
    
    // Access Token 관련 기능
    fun validateAccessToken(token: String): TokenValidationResult {
        return tokenProvider.validateAccessToken(token)
    }
    
    // Refresh Token 관련 기능
    fun validateRefreshToken(token: String): Boolean {
        return tokenProvider.validateRefreshToken(token)
    }
    
    fun isRefreshTokenExpired(token: String): Boolean {
        return tokenProvider.isRefreshTokenExpired(token)
    }
    
    // 토큰 갱신 기능
    fun refreshTokensWithExtension(refreshToken: String): String? {
        // Refresh Token이 만료되었는지 확인
        if (tokenProvider.isRefreshTokenExpired(refreshToken)) {
            return null
        }
        
        // Access Token 새로 발급
        val userId = tokenProvider.getUserIdFromRefreshToken(refreshToken) ?: return null
        val user = userRepository.findById(userId) ?: return null
        val newAccessToken = tokenProvider.createAccessToken(user)
        
        // Refresh Token 유효기간 연장
        tokenProvider.extendRefreshToken(refreshToken)
        
        return newAccessToken
    }
}