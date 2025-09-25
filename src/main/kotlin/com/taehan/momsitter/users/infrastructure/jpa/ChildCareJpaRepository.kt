package com.taehan.momsitter.users.infrastructure.jpa

import com.taehan.momsitter.users.domain.model.ChildCare
import org.springframework.data.jpa.repository.JpaRepository

interface ChildCareJpaRepository : JpaRepository<ChildCare, Long> {
    fun findByUserId(userId: Long): List<ChildCare>
}