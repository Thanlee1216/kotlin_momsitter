package com.taehan.momsitter.users.infrastructure.impl

import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.UserRepository
import com.taehan.momsitter.users.infrastructure.jpa.UserJpaRepository
import org.springframework.stereotype.Repository
import kotlin.jvm.optionals.getOrNull

@Repository
class UserRepositoryImpl(
    private val userJpaRepository : UserJpaRepository
) : UserRepository {
    override fun save(user: User): User {
        return userJpaRepository.save(user)
    }

    override fun findById(id: Long): User? {
        return userJpaRepository.findById(id).getOrNull()
    }

    override fun findByLoginId(loginId: String): User? {
        return userJpaRepository.findByLoginId(loginId)
    }

    override fun delete(user: User) {
        return userJpaRepository.delete(user)
    }
}