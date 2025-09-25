package com.taehan.momsitter.users.interfaces.presentation.dto.response

import io.swagger.v3.oas.annotations.media.Schema

sealed class SitterResponse {
    
    data class CreateSitter(
        @Schema(description = "시터 프로필 등록 결과 메시지", example = "시터 프로필 등록 성공") val message: String,
        @Schema(description = "등록된 시터 프로필 ID", example = "1") val sitterId: Long
    )
    
    data class UpdateSitter(
        @Schema(description = "시터 프로필 수정 결과 메시지", example = "시터 프로필 수정 성공") val message: String
    )
    
    data class GetSitter(
        @Schema(description = "시터 프로필 정보") val sitter: SitterInfo?
    )
    
    data class SitterInfo(
        @Schema(description = "시터 프로필 ID", example = "1") val sitterId: Long,
        @Schema(description = "자기소개", example = "안녕하세요! 경력 3년의 전문 시터입니다.") val introduction: String,
        @Schema(description = "경력 사항", example = "3년간 유치원에서 근무") val experience: String,
        @Schema(description = "시간당 요금", example = "15000") val hourlyRate: Int,
        @Schema(description = "가능 지역 목록") val availableAreas: List<String>,
        @Schema(description = "보유 자격증 목록") val certifications: List<String>?,
        @Schema(description = "돌보기 가능 연령대") val careableAges: List<String>
    )
}