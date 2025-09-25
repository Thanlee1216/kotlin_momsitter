package com.taehan.momsitter.users.domain.component

import com.taehan.momsitter.users.domain.constant.TokenValidationResult
import com.taehan.momsitter.users.domain.model.User

interface TokenProvider {
    // Access Token 관련
    fun createAccessToken(user: User): String
    fun validateAccessToken(token: String): TokenValidationResult
    fun getUserFromAccessToken(token: String): User
    
    // Refresh Token 관련
    fun generateRefreshToken(user: User, deviceId: String): String
    fun validateRefreshToken(token: String): Boolean
    fun isRefreshTokenExpired(token: String): Boolean
    fun extendRefreshToken(token: String): Boolean
    fun revokeRefreshToken(token: String)
    fun revokeAllUserTokens(userId: Long)
    fun getUserIdFromRefreshToken(token: String): Long?
}