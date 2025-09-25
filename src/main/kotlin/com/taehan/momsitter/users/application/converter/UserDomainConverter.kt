package com.taehan.momsitter.users.application.converter

import com.taehan.momsitter.users.application.dto.request.*
import com.taehan.momsitter.users.application.dto.response.*
import com.taehan.momsitter.users.domain.model.User
import org.springframework.stereotype.Component

@Component
class UserDomainConverter {

    // Command -> Aggregate 변환
    fun toUser(command: UserCommand.CreateUser): User {
        return User(
            name = command.name,
            birthDate = command.birthDate,
            gender = command.gender,
            loginId = command.loginId,
            password = command.password,
            email = command.email,
            customerType = command.customerType
        )
    }

    // Aggregate -> Result 변환
    fun toLoginResult(success: Boolean, message: String, user: User?, accessToken: String?, refreshToken: String?): UserResult.Login {
        return UserResult.Login(
            success = success,
            message = message,
            user = user?.let { toUserResult(it) },
            accessToken = accessToken,
            refreshToken = refreshToken
        )
    }

    fun toLogoutResult(success: Boolean, message: String): UserResult.Logout {
        return UserResult.Logout(
            success = success,
            message = message
        )
    }

    fun toCreateUserResult(success: Boolean, message: String, user: User?): UserResult.CreateUser {
        return UserResult.CreateUser(
            success = success,
            message = message,
            userId = user?.id
        )
    }

    fun toGetUserResult(success: Boolean, user: User?): UserResult.GetUser {
        return UserResult.GetUser(
            success = success,
            user = user?.let { toUserResult(it) }
        )
    }

    fun toUpdateUserResult(success: Boolean, message: String): UserResult.UpdateUser {
        return UserResult.UpdateUser(
            success = success,
            message = message
        )
    }

    // User -> UserResult 변환
    private fun toUserResult(user: User): UserResult.UserInfo {
        return UserResult.UserInfo(
            id = user.id,
            name = user.name,
            customerType = user.customerType
        )
    }

}