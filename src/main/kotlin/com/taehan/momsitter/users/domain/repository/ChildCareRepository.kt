package com.taehan.momsitter.users.domain.repository

import com.taehan.momsitter.users.domain.model.ChildCare

interface ChildCareRepository {
    fun save(childCare: ChildCare): ChildCare
    fun findById(id: Long): ChildCare?
    fun findByUserId(userId: Long): List<ChildCare>
    fun delete(childCare: ChildCare)
}