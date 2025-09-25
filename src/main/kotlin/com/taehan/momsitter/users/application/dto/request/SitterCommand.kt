package com.taehan.momsitter.users.application.dto.request

class SitterCommand {
    data class CreateSitter(
        val userId: Long,
        val introduction: String,
        val experience: String,
        val hourlyRate: Int,
        val availableAreas: List<String>,
        val certifications: List<String>?,
        val careableAges: List<String>
    )

    data class UpdateSitter(
        val userId: Long,
        val sitterId: Long,
        val introduction: String?,
        val experience: String?,
        val hourlyRate: Int?,
        val availableAreas: List<String>?,
        val certifications: List<String>?,
        val careableAges: List<String>?
    )
}