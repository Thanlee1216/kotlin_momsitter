package com.taehan.momsitter.users.infrastructure.jpa

import com.taehan.momsitter.users.domain.model.User
import org.springframework.data.jpa.repository.JpaRepository

interface UserJpaRepository : JpaRepository<User, Long> {
    fun findByLoginId(loginId: String): User?
}