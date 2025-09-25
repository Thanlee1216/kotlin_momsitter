package com.taehan.momsitter.users.infrastructure.impl

import com.taehan.momsitter.users.domain.model.ChildCare
import com.taehan.momsitter.users.domain.repository.ChildCareRepository
import com.taehan.momsitter.users.infrastructure.jpa.ChildCareJpaRepository
import org.springframework.stereotype.Repository
import kotlin.jvm.optionals.getOrNull

@Repository
class ChildCareRepositoryImpl(
    private val childCareJpaRepository: ChildCareJpaRepository
) : ChildCareRepository {
    
    override fun save(childCare: ChildCare): ChildCare {
        return childCareJpaRepository.save(childCare)
    }
    
    override fun findById(id: Long): ChildCare? {
        return childCareJpaRepository.findById(id).getOrNull()
    }
    
    override fun findByUserId(userId: Long): List<ChildCare> {
        return childCareJpaRepository.findByUserId(userId)
    }
    
    override fun delete(childCare: ChildCare) {
        childCareJpaRepository.delete(childCare)
    }
}