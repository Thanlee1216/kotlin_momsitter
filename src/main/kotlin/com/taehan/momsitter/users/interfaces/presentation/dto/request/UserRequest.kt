package com.taehan.momsitter.users.interfaces.presentation.dto.request

import io.swagger.v3.oas.annotations.media.Schema

sealed class UserRequest {
    
    data class LoginUser(
        @Schema(description = "로그인 ID", example = "user123") val loginId: String,
        @Schema(description = "비밀번호", example = "Pass123!", format = "password") val password: String
    )
    
    data class CreateUser(
        @Schema(description = "이름", example = "김사용자") val name: String,
        @Schema(description = "생년월일", pattern = "^\\d{8}$", example = "19900101") val birthDate: String,
        @Schema(description = "성별", allowableValues = ["M", "W"], example = "M") val gender: String,
        @Schema(description = "로그인 ID", example = "user123") val loginId: String,
        @Schema(description = "비밀번호 (문자+숫자+특수문자 조합, 7자리 이상)", example = "Pass123!", format = "password", minLength = 7) val password: String,
        @Schema(description = "메일주소", example = "user@example.com", format = "email") val email: String,
        @Schema(description = "고객 타입 (S: 시터, P: 부모, SP: 시터+부모)", allowableValues = ["S", "P", "SP"], example = "P") val customerType: String
    )
    
    data class UpdateUser(
        @Schema(description = "이름", example = "김사용자") val name: String?,
        @Schema(description = "메일주소", example = "user@example.com", format = "email") val email: String?
    )
}