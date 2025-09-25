package com.taehan.momsitter.users.domain.repository

import com.taehan.momsitter.users.domain.model.SitterProfile

interface SitterProfileRepository {
    fun save(sitterProfile: SitterProfile): SitterProfile
    fun findById(id: Long): SitterProfile?
    fun findByUserId(userId: Long): SitterProfile?
    fun delete(sitterProfile: SitterProfile)
}