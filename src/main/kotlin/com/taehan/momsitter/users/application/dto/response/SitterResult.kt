package com.taehan.momsitter.users.application.dto.response

class SitterResult {
    data class CreateSitter(
        val success: Boolean,
        val message: String,
        val sitterId: Long?
    )

    data class UpdateSitter(
        val success: Boolean,
        val message: String
    )
    
    data class GetSitter(
        val success: Boolean,
        val sitter: SitterInfo?
    )
    
    data class SitterInfo(
        val sitterId: Long,
        val introduction: String,
        val experience: String,
        val hourlyRate: Int,
        val availableAreas: List<String>,
        val certifications: List<String>?,
        val careableAges: List<String>
    )
}