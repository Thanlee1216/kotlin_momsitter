package com.taehan.momsitter.users.domain.repository

import com.taehan.momsitter.users.domain.model.RefreshToken

interface RefreshTokenRepository {
    fun save(refreshToken: RefreshToken): RefreshToken
    fun findByRefreshToken(token: String): RefreshToken?
    fun deleteByRefreshToken(token: String)
    fun deleteByUserId(userId: Long)
    fun deleteByUserIdAndDeviceId(userId: Long, deviceId: String)
}