package com.taehan.momsitter.users.interfaces.presentation.dto.response

import io.swagger.v3.oas.annotations.media.Schema

sealed class ChildResponse {
    
    data class CreateChild(
        @Schema(description = "아이 등록 결과 메시지", example = "아이 정보 등록 성공") val message: String,
        @Schema(description = "등록된 아이 ID", example = "1") val childId: Long
    )
    
    data class UpdateChild(
        @Schema(description = "아이 수정 결과 메시지", example = "아이 정보 수정 성공") val message: String
    )
    
    data class GetChildren(
        @Schema(description = "아이 목록") val children: List<ChildInfo>
    )
    
    data class GetChild(
        @Schema(description = "아이 정보") val child: ChildInfo?
    )
    
    data class ChildInfo(
        @Schema(description = "아이 ID", example = "1") val childId: Long,
        @Schema(description = "아이 이름", example = "김아이") val childName: String,
        @Schema(description = "아이 생년월일", example = "20150301") val childBirthDate: String,
        @Schema(description = "아이 성별", example = "M") val childGender: String,
        @Schema(description = "특별사항", example = "알레르기: 견과류") val specialNotes: String?
    )
}