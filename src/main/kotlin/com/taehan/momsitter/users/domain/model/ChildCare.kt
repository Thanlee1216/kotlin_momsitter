package com.taehan.momsitter.users.domain.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "CHILD_CARES")
class ChildCare(
    userId: Long,
    childName: String,
    childBirthDate: String,
    childGender: String,
    specialNotes: String?
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "care_id")
    val id: Long = 0 // 아이 돌봄 정보 고유 ID

    @Column(name = "user_id", nullable = false)
    var userId: Long = userId // 부모 사용자 ID (외래키)
        protected set

    @Column(name = "child_name", nullable = false)
    var childName: String = childName // 아이 이름 (예: "김아이")

    @Column(name = "child_birth_date", nullable = false)
    var childBirthDate: String = childBirthDate // 아이 생년월일 (YYYYMMDD 형식, 예: "20150301")

    @Column(name = "child_gender", nullable = false)
    var childGender: String = childGender // 아이 성별 (M: 남자, W: 여자)

    @Column(name = "special_notes", columnDefinition = "TEXT")
    var specialNotes: String? = specialNotes // 특별사항 (예: "알레르기: 견과류")

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now() // 등록일시
        protected set

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now() // 수정일시
        protected set

    fun updateChildInfo(childName: String?, childBirthDate: String?, childGender: String?, specialNotes: String?) {
        childName?.let { this.childName = it }
        childBirthDate?.let { this.childBirthDate = it }
        childGender?.let { this.childGender = it }
        this.specialNotes = specialNotes
        this.updatedAt = LocalDateTime.now()
    }
}