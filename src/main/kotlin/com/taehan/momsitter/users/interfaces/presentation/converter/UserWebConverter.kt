package com.taehan.momsitter.users.interfaces.presentation.converter

import com.taehan.momsitter.users.application.dto.request.*
import com.taehan.momsitter.users.application.dto.response.*
import com.taehan.momsitter.users.interfaces.presentation.dto.request.*
import com.taehan.momsitter.users.interfaces.presentation.dto.response.*
import org.springframework.stereotype.Component

@Component
class UserWebConverter {

    // Request -> Command 변환
    fun toLoginCommand(request: UserRequest.LoginUser, deviceId: String): UserCommand.LoginUser {
        return UserCommand.LoginUser(
            loginId = request.loginId,
            password = request.password,
            deviceId = deviceId
        )
    }

    fun toCreateUserCommand(request: UserRequest.CreateUser): UserCommand.CreateUser {
        return UserCommand.CreateUser(
            name = request.name,
            birthDate = request.birthDate,
            gender = request.gender,
            loginId = request.loginId,
            password = request.password,
            email = request.email,
            customerType = request.customerType
        )
    }

    fun toUpdateUserCommand(id: Long, request: UserRequest.UpdateUser): UserCommand.UpdateUser {
        return UserCommand.UpdateUser(
            id = id,
            name = request.name,
            email = request.email
        )
    }

    fun toCreateChildCommand(userId: Long, request: ChildRequest.CreateChild): ChildCommand.CreateChild {
        return ChildCommand.CreateChild(
            userId = userId,
            childName = request.childName,
            childBirthDate = request.childBirthDate,
            childGender = request.childGender,
            specialNotes = request.specialNotes
        )
    }

    fun toUpdateChildCommand(userId: Long, childId: Long, request: ChildRequest.UpdateChild): ChildCommand.UpdateChild {
        return ChildCommand.UpdateChild(
            userId = userId,
            childId = childId,
            childName = request.childName,
            childBirthDate = request.childBirthDate,
            childGender = request.childGender,
            specialNotes = request.specialNotes
        )
    }

    fun toCreateSitterCommand(userId: Long, request: SitterRequest.CreateSitter): SitterCommand.CreateSitter {
        return SitterCommand.CreateSitter(
            userId = userId,
            introduction = request.introduction,
            experience = request.experience,
            hourlyRate = request.hourlyRate,
            availableAreas = request.availableAreas,
            certifications = request.certifications,
            careableAges = request.careableAges
        )
    }

    fun toUpdateSitterCommand(userId: Long, sitterId: Long, request: SitterRequest.UpdateSitter): SitterCommand.UpdateSitter {
        return SitterCommand.UpdateSitter(
            userId = userId,
            sitterId = sitterId,
            introduction = request.introduction,
            experience = request.experience,
            hourlyRate = request.hourlyRate,
            availableAreas = request.availableAreas,
            certifications = request.certifications,
            careableAges = request.careableAges
        )
    }

    // Result -> Response 변환
    fun toLoginResponse(result: UserResult.Login): UserResponse.Login {
        return UserResponse.Login(
            message = result.message,
            user = UserResponse.UserInfo(
                id = result.user!!.id,
                name = result.user.name,
                customerType = result.user.customerType
            )
        )
    }

    fun toLogoutResponse(result: UserResult.Logout): UserResponse.Logout {
        return UserResponse.Logout(result.message)
    }

    fun toCreateUserResponse(result: UserResult.CreateUser): UserResponse.CreateUser {
        return UserResponse.CreateUser(
            message = result.message,
            userId = result.userId!!
        )
    }

    fun toGetUserResponse(result: UserResult.GetUser): UserResponse.GetUser {
        return UserResponse.GetUser(
            user = UserResponse.UserInfo(
                id = result.user!!.id,
                name = result.user.name,
                customerType = result.user.customerType
            )
        )
    }

    fun toUpdateUserResponse(result: UserResult.UpdateUser): UserResponse.UpdateUser {
        return UserResponse.UpdateUser(result.message)
    }

    fun toCreateChildResponse(result: ChildResult.CreateChild): ChildResponse.CreateChild {
        return ChildResponse.CreateChild(
            message = result.message,
            childId = result.childId!!
        )
    }

    fun toUpdateChildResponse(result: ChildResult.UpdateChild): ChildResponse.UpdateChild {
        return ChildResponse.UpdateChild(result.message)
    }

    fun toCreateSitterResponse(result: SitterResult.CreateSitter): SitterResponse.CreateSitter {
        return SitterResponse.CreateSitter(
            message = result.message,
            sitterId = result.sitterId!!
        )
    }

    fun toUpdateSitterResponse(result: SitterResult.UpdateSitter): SitterResponse.UpdateSitter {
        return SitterResponse.UpdateSitter(result.message)
    }
    
    fun toGetChildrenResponse(result: ChildResult.GetChildren): ChildResponse.GetChildren {
        val children = result.children.map { childInfo ->
            ChildResponse.ChildInfo(
                childId = childInfo.childId,
                childName = childInfo.childName,
                childBirthDate = childInfo.childBirthDate,
                childGender = childInfo.childGender,
                specialNotes = childInfo.specialNotes
            )
        }
        
        return ChildResponse.GetChildren(children)
    }
    
    fun toGetChildResponse(result: ChildResult.GetChild): ChildResponse.GetChild {
        val child = result.child?.let { childInfo ->
            ChildResponse.ChildInfo(
                childId = childInfo.childId,
                childName = childInfo.childName,
                childBirthDate = childInfo.childBirthDate,
                childGender = childInfo.childGender,
                specialNotes = childInfo.specialNotes
            )
        }
        
        return ChildResponse.GetChild(child)
    }
    
    fun toGetSitterResponse(result: SitterResult.GetSitter): SitterResponse.GetSitter {
        val sitter = result.sitter?.let { sitterInfo ->
            SitterResponse.SitterInfo(
                sitterId = sitterInfo.sitterId,
                introduction = sitterInfo.introduction,
                experience = sitterInfo.experience,
                hourlyRate = sitterInfo.hourlyRate,
                availableAreas = sitterInfo.availableAreas,
                certifications = sitterInfo.certifications,
                careableAges = sitterInfo.careableAges
            )
        }
        
        return SitterResponse.GetSitter(sitter)
    }
}