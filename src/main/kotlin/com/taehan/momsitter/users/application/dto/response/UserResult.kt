package com.taehan.momsitter.users.application.dto.response

class UserResult {
    data class Logout(
        val success: Boolean,
        val message: String
    )

    data class CreateUser(
        val success: Boolean,
        val message: String,
        val userId: Long?
    )

    data class Login(
        val success: Boolean,
        val message: String,
        val user: UserInfo?,
        val accessToken: String?,
        val refreshToken: String?
    )

    data class GetUser(
        val success: Boolean,
        val user: UserInfo?
    )

    data class UserInfo(
        val id: Long,
        val name: String,
        val customerType: String
    )

    data class UpdateUser(
        val success: Boolean,
        val message: String
    )
}