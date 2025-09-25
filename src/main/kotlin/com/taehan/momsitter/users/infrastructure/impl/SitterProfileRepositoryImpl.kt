package com.taehan.momsitter.users.infrastructure.impl

import com.taehan.momsitter.users.domain.model.SitterProfile
import com.taehan.momsitter.users.domain.repository.SitterProfileRepository
import com.taehan.momsitter.users.infrastructure.jpa.SitterProfileJpaRepository
import org.springframework.stereotype.Repository
import kotlin.jvm.optionals.getOrNull

@Repository
class SitterProfileRepositoryImpl(
    private val sitterProfileJpaRepository: SitterProfileJpaRepository
) : SitterProfileRepository {
    
    override fun save(sitterProfile: SitterProfile): SitterProfile {
        return sitterProfileJpaRepository.save(sitterProfile)
    }
    
    override fun findById(id: Long): SitterProfile? {
        return sitterProfileJpaRepository.findById(id).getOrNull()
    }
    
    override fun findByUserId(userId: Long): SitterProfile? {
        return sitterProfileJpaRepository.findTopByUserIdOrderByIdDesc(userId)
    }
    
    override fun delete(sitterProfile: SitterProfile) {
        sitterProfileJpaRepository.delete(sitterProfile)
    }
}