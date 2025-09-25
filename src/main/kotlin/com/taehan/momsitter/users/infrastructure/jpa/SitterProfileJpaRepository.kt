package com.taehan.momsitter.users.infrastructure.jpa

import com.taehan.momsitter.users.domain.model.SitterProfile
import org.springframework.data.jpa.repository.JpaRepository

interface SitterProfileJpaRepository : JpaRepository<SitterProfile, Long> {
    fun findTopByUserIdOrderByIdDesc(userId: Long): SitterProfile?
}