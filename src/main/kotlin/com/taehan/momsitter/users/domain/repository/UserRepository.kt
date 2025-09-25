package com.taehan.momsitter.users.domain.repository

import com.taehan.momsitter.users.domain.model.User

interface UserRepository {
    fun save(user: User): User
    fun findById(id: Long): User?
    fun findByLoginId(loginId: String): User?
    fun delete(user: User)
}