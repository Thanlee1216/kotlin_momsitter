package com.taehan.momsitter.users.infrastructure.jpa

import com.taehan.momsitter.users.domain.model.RefreshToken
import org.springframework.data.jpa.repository.JpaRepository

interface RefreshTokenJpaRepository : JpaRepository<RefreshToken, Long> {
    fun findByRefreshToken(token: String): RefreshToken?
    fun deleteByRefreshToken(token: String)
    fun deleteByUserId(userId: Long)
    fun deleteByUserIdAndDeviceId(userId: Long, deviceId: String)
}