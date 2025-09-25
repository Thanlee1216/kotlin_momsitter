package com.taehan.momsitter.users.domain.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "SITTER_PROFILES")
class SitterProfile(
    userId: Long,
    introduction: String,
    experience: String,
    hourlyRate: Int,
    availableAreas: String,
    certifications: String?,
    careableAges: String
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profile_id")
    val id: Long = 0 // 시터 프로필 고유 ID

    @Column(name = "user_id", nullable = false)
    var userId: Long = userId // 시터 사용자 ID (외래키)
        protected set

    @Column(name = "introduction", columnDefinition = "TEXT")
    var introduction: String = introduction // 자기소개 (예: "안녕하세요! 경력 3년의 전문 시터입니다.")

    @Column(name = "experience", columnDefinition = "TEXT")
    var experience: String = experience // 경력 사항 (예: "3년간 유치원에서 근무, 아이 돌보기 경력 5년")

    @Column(name = "hourly_rate", nullable = false)
    var hourlyRate: Int = hourlyRate // 시간당 요금(원) (예: 15000, 최소 10000원)

    @Column(name = "available_areas", columnDefinition = "TEXT")
    var availableAreas: String = availableAreas // 가능 지역 목록 (CSV 형식, 예: "강남구,서초구,송파구")

    @Column(name = "certifications", columnDefinition = "TEXT")
    var certifications: String? = certifications // 보유 자격증 목록 (CSV 형식, 예: "보육교사 2급,응급처치 자격증")

    @Column(name = "careable_ages", nullable = false)
    var careableAges: String = careableAges // 돌보기 가능한 아이 연령대 (CSV 형식, 예: "0-2세,3-5세,6-8세")

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now() // 등록일시
        protected set

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now() // 수정일시
        protected set

    fun updateProfile(
        introduction: String?,
        experience: String?,
        hourlyRate: Int?,
        availableAreas: String?,
        certifications: String?,
        careableAges: String?
    ) {
        introduction?.let { this.introduction = it }
        experience?.let { this.experience = it }
        hourlyRate?.let { this.hourlyRate = it }
        availableAreas?.let { this.availableAreas = it }
        this.certifications = certifications
        careableAges?.let { this.careableAges = it }
        this.updatedAt = LocalDateTime.now()
    }
}