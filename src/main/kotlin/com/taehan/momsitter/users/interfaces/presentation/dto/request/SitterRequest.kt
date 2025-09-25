package com.taehan.momsitter.users.interfaces.presentation.dto.request

import io.swagger.v3.oas.annotations.media.Schema

sealed class SitterRequest {
    
    data class CreateSitter(
        @Schema(description = "자기소개", example = "안녕하세요! 경력 3년의 전문 시터입니다.") val introduction: String,
        @Schema(description = "경력 사항", example = "3년간 유치원에서 근무, 아이 돌보기 경력 5년") val experience: String,
        @Schema(description = "시간당 요금(원)", example = "15000", minimum = "10000") val hourlyRate: Int,
        @Schema(description = "가능 지역 목록", example = "[\"강남구\", \"서초구\", \"송파구\"]") val availableAreas: List<String>,
        @Schema(description = "보유 자격증 목록", example = "[\"보육교사 2급\", \"응급처치 자격증\"]") val certifications: List<String>?,
        @Schema(description = "돌보기 가능한 아이 연령대", example = "[\"0-2세\", \"3-5세\", \"6-8세\"]") val careableAges: List<String>
    )
    
    data class UpdateSitter(
        @Schema(description = "자기소개", example = "안녕하세요! 경력 3년의 전문 시터입니다.") val introduction: String?,
        @Schema(description = "경력 사항", example = "3년간 유치원에서 근무, 아이 돌보기 경력 5년") val experience: String?,
        @Schema(description = "시간당 요금(원)", example = "15000", minimum = "10000") val hourlyRate: Int?,
        @Schema(description = "가능 지역 목록", example = "[\"강남구\", \"서초구\", \"송파구\"]") val availableAreas: List<String>?,
        @Schema(description = "보유 자격증 목록", example = "[\"보육교사 2급\", \"응급처치 자격증\"]") val certifications: List<String>?,
        @Schema(description = "돌보기 가능한 아이 연령대", example = "[\"0-2세\", \"3-5세\", \"6-8세\"]") val careableAges: List<String>?
    )
}