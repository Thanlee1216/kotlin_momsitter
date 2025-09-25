package com.taehan.momsitter.users.domain.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "REFRESH_TOKENS")
class RefreshToken(
    userId: Long,
    deviceId: String,
    refreshToken: String,
    expiresAt: LocalDateTime
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "token_id")
    val id: Long = 0

    @Column(name = "user_id", nullable = false)
    var userId: Long = userId // 사용자 ID (외래키)
        protected set

    @Column(name = "device_id", nullable = false)
    var deviceId: String = deviceId
        protected set

    @Column(name = "refresh_token", nullable = false, columnDefinition = "TEXT")
    var refreshToken: String = refreshToken
        protected set

    @Column(name = "expires_at", nullable = false)
    var expiresAt: LocalDateTime = expiresAt

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
        protected set

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
}