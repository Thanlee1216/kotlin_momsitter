package com.taehan.momsitter.users.infrastructure.impl

import com.taehan.momsitter.users.domain.model.RefreshToken
import com.taehan.momsitter.users.domain.repository.RefreshTokenRepository
import com.taehan.momsitter.users.infrastructure.jpa.RefreshTokenJpaRepository
import org.springframework.stereotype.Repository

@Repository
class RefreshTokenRepositoryImpl(
    private val refreshTokenJpaRepository : RefreshTokenJpaRepository
) : RefreshTokenRepository {
    override fun save(refreshToken: RefreshToken): RefreshToken {
        return refreshTokenJpaRepository.save(refreshToken)
    }

    override fun findByRefreshToken(token: String): RefreshToken? {
        return refreshTokenJpaRepository.findByRefreshToken(token)
    }

    override fun deleteByRefreshToken(token: String) {
        return refreshTokenJpaRepository.deleteByRefreshToken(token)
    }

    override fun deleteByUserId(userId: Long) {
        return refreshTokenJpaRepository.deleteByUserId(userId)
    }

    override fun deleteByUserIdAndDeviceId(userId: Long, deviceId: String) {
        return refreshTokenJpaRepository.deleteByUserIdAndDeviceId(userId, deviceId)
    }
}