package com.taehan.momsitter.users.domain.service

import com.taehan.momsitter.users.domain.model.ChildCare
import com.taehan.momsitter.users.domain.repository.ChildCareRepository
import org.springframework.stereotype.Service

@Service
class ChildCareService(
    private val childCareRepository: ChildCareRepository
) {
    
    fun createChildCare(
        userId: Long, 
        childName: String, 
        childBirthDate: String, 
        childGender: String, 
        specialNotes: String?
    ): ChildCare {
        val childCare = ChildCare(
            userId = userId,
            childName = childName,
            childBirthDate = childBirthDate,
            childGender = childGender,
            specialNotes = specialNotes
        )
        return childCareRepository.save(childCare)
    }
    
    fun findById(id: Long): ChildCare? {
        return childCareRepository.findById(id)
    }
    
    fun findByUserId(userId: Long): List<ChildCare> {
        return childCareRepository.findByUserId(userId)
    }
    
    fun updateChildCare(
        childCare: ChildCare, 
        childName: String?, 
        childBirthDate: String?, 
        childGender: String?, 
        specialNotes: String?
    ): ChildCare {
        childCare.updateChildInfo(childName, childBirthDate, childGender, specialNotes)
        return childCareRepository.save(childCare)
    }
}