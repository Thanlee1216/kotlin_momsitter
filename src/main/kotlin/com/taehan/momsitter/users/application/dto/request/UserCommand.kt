package com.taehan.momsitter.users.application.dto.request

class UserCommand {
    data class CreateUser(
        val name: String,
        val birthDate: String,
        val gender: String,
        val loginId: String,
        val password: String,
        val email: String,
        val customerType: String
    )

    data class UpdateUser(
        val id: Long,
        val name: String?,
        val email: String?
    )

    data class LoginUser(
        val loginId: String,
        val password: String,
        val deviceId: String
    )
}