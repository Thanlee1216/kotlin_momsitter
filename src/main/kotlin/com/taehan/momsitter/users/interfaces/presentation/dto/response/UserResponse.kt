package com.taehan.momsitter.users.interfaces.presentation.dto.response

import io.swagger.v3.oas.annotations.media.Schema

class UserResponse {
    data class Logout(
        @Schema(description = "로그아웃 결과 메시지", example = "로그아웃 성공") val message: String
    )

    data class Login(
        @Schema(description = "로그인 결과 메시지", example = "로그인 성공") val message: String,
        @Schema(description = "사용자 정보") val user: UserInfo
    )

    data class CreateUser(
        @Schema(description = "회원가입 결과 메시지", example = "사용자 생성 성공") val message: String,
        @Schema(description = "생성된 사용자 ID", example = "1") val userId: Long
    )

    data class GetUser(
        @Schema(description = "사용자 정보") val user: UserInfo
    )

    data class UserInfo(
        @Schema(description = "사용자 ID", example = "1") val id: Long,
        @Schema(description = "사용자 이름", example = "김사용자") val name: String,
        @Schema(description = "고객 타입", allowableValues = ["S", "P", "SP"], example = "P") val customerType: String
    )

    data class UpdateUser(
        @Schema(description = "사용자 수정 결과 메시지", example = "사용자 수정 성공") val message: String
    )
}