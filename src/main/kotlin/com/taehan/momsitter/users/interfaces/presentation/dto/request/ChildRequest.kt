package com.taehan.momsitter.users.interfaces.presentation.dto.request

import io.swagger.v3.oas.annotations.media.Schema

sealed class ChildRequest {
    
    data class CreateChild(
        @Schema(description = "아이 이름", example = "김아이") val childName: String,
        @Schema(description = "아이 생년월일", pattern = "^\\d{8}$", example = "20150301") val childBirthDate: String,
        @Schema(description = "아이 성별", allowableValues = ["M", "W"], example = "M") val childGender: String,
        @Schema(description = "특별사항", example = "알레르기: 견과류") val specialNotes: String?
    )
    
    data class UpdateChild(
        @Schema(description = "아이 이름", example = "김아이") val childName: String?,
        @Schema(description = "아이 생년월일", pattern = "^\\d{8}$", example = "20150301") val childBirthDate: String?,
        @Schema(description = "아이 성별", allowableValues = ["M", "W"], example = "M") val childGender: String?,
        @Schema(description = "특별사항", example = "알레르기: 견과류") val specialNotes: String?
    )
}