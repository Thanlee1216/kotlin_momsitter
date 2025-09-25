package com.taehan.momsitter.users.domain.service

import com.taehan.momsitter.users.domain.model.SitterProfile
import com.taehan.momsitter.users.domain.repository.SitterProfileRepository
import org.springframework.stereotype.Service

@Service
class SitterProfileService(
    private val sitterProfileRepository: SitterProfileRepository
) {
    
    fun createSitterProfile(
        userId: Long,
        introduction: String,
        experience: String,
        hourlyRate: Int,
        availableAreas: List<String>,
        certifications: List<String>?,
        careableAges: List<String>
    ): SitterProfile {
        val sitterProfile = SitterProfile(
            userId = userId,
            introduction = introduction,
            experience = experience,
            hourlyRate = hourlyRate,
            availableAreas = availableAreas.joinToString(","),
            certifications = certifications?.joinToString(","),
            careableAges = careableAges.joinToString(",")
        )
        return sitterProfileRepository.save(sitterProfile)
    }
    
    fun findById(id: Long): SitterProfile? {
        return sitterProfileRepository.findById(id)
    }
    
    fun findByUserId(userId: Long): SitterProfile? {
        return sitterProfileRepository.findByUserId(userId)
    }
    
    fun updateSitterProfile(
        sitterProfile: SitterProfile,
        introduction: String?,
        experience: String?,
        hourlyRate: Int?,
        availableAreas: List<String>?,
        certifications: List<String>?,
        careableAges: List<String>?
    ): SitterProfile {
        sitterProfile.updateProfile(
            introduction = introduction,
            experience = experience,
            hourlyRate = hourlyRate,
            availableAreas = availableAreas?.joinToString(","),
            certifications = certifications?.joinToString(","),
            careableAges = careableAges?.joinToString(",")
        )
        return sitterProfileRepository.save(sitterProfile)
    }
}