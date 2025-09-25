package com.taehan.momsitter.users.application.facade

import com.taehan.momsitter.users.application.converter.UserDomainConverter
import com.taehan.momsitter.users.application.dto.request.*
import com.taehan.momsitter.users.application.dto.response.*
import com.taehan.momsitter.users.domain.service.AuthService
import com.taehan.momsitter.users.domain.service.UserService
import com.taehan.momsitter.users.domain.service.ChildCareService
import com.taehan.momsitter.users.domain.service.SitterProfileService
import org.springframework.stereotype.Component

@Component
class UserFacade(
    private val authService: AuthService,
    private val userService: UserService,
    private val childCareService: ChildCareService,
    private val sitterProfileService: SitterProfileService,
    private val userDomainConverter: UserDomainConverter
) {

    // 인증 관련 유스케이스
    fun login(command: UserCommand.LoginUser): UserResult.Login {
        val user = authService.authenticateUser(command.loginId, command.password)
            ?: return userDomainConverter.toLoginResult(
                success = false,
                message = "로그인 실패",
                user = null,
                accessToken = null,
                refreshToken = null
            )
        
        val (accessToken, refreshToken) = authService.login(user, command.deviceId)
        
        return userDomainConverter.toLoginResult(
            success = true,
            message = "로그인 성공",
            user = user,
            accessToken = accessToken,
            refreshToken = refreshToken
        )
    }

    fun logout(refreshToken: String?): UserResult.Logout {
        authService.logout(refreshToken)
        
        return userDomainConverter.toLogoutResult(
            success = true,
            message = "로그아웃 성공"
        )
    }

    // 사용자 관리 유스케이스
    fun createUser(command: UserCommand.CreateUser): UserResult.CreateUser {
        return try {
            val user = userDomainConverter.toUser(command)
            val savedUser = userService.createUser(user)
            
            userDomainConverter.toCreateUserResult(
                success = true,
                message = "사용자 생성 성공",
                user = savedUser
            )
        } catch (e: Exception) {
            userDomainConverter.toCreateUserResult(
                success = false,
                message = "사용자 생성 실패: ${e.message}",
                user = null
            )
        }
    }

    fun getUser(id: Long): UserResult.GetUser {
        val user = userService.findById(id)
            ?: return userDomainConverter.toGetUserResult(
                success = false,
                user = null
            )
        
        return userDomainConverter.toGetUserResult(
            success = true,
            user = user
        )
    }

    fun updateUser(command: UserCommand.UpdateUser): UserResult.UpdateUser {
        return try {
            val user = userService.findById(command.id)
                ?: return userDomainConverter.toUpdateUserResult(
                    success = false,
                    message = "사용자를 찾을 수 없습니다"
                )
            
            // 사용자 정보 업데이트
            userService.updateUser(user, command.name, command.email)
            
            userDomainConverter.toUpdateUserResult(
                success = true,
                message = "사용자 수정 성공"
            )
        } catch (e: Exception) {
            userDomainConverter.toUpdateUserResult(
                success = false,
                message = "사용자 수정 실패: ${e.message}"
            )
        }
    }

    // ChildCare 관련 유스케이스
    fun createChild(command: ChildCommand.CreateChild): ChildResult.CreateChild {
        return try {
            // 사용자 customerType 확인 및 업데이트
            val user = userService.findById(command.userId)
                ?: return ChildResult.CreateChild(
                    success = false,
                    message = "사용자를 찾을 수 없습니다",
                    childId = null
                )
            
            // customerType이 S만 있으면 SP로 업데이트
            if (user.customerType == "S") {
                userService.updateCustomerType(user.id, "SP")
            }
            
            val savedChildCare = childCareService.createChildCare(
                userId = command.userId,
                childName = command.childName,
                childBirthDate = command.childBirthDate,
                childGender = command.childGender,
                specialNotes = command.specialNotes
            )
            
            ChildResult.CreateChild(
                success = true,
                message = "아이 정보 등록 성공",
                childId = savedChildCare.id
            )
        } catch (e: Exception) {
            ChildResult.CreateChild(
                success = false,
                message = "아이 정보 등록 실패: ${e.message}",
                childId = null
            )
        }
    }

    fun updateChild(command: ChildCommand.UpdateChild): ChildResult.UpdateChild {
        return try {
            val childCare = childCareService.findById(command.childId)
                ?: return ChildResult.UpdateChild(
                    success = false,
                    message = "아이 정보를 찾을 수 없습니다"
                )
            
            childCareService.updateChildCare(
                childCare = childCare,
                childName = command.childName,
                childBirthDate = command.childBirthDate,
                childGender = command.childGender,
                specialNotes = command.specialNotes
            )
            
            ChildResult.UpdateChild(
                success = true,
                message = "아이 정보 수정 성공"
            )
        } catch (e: Exception) {
            ChildResult.UpdateChild(
                success = false,
                message = "아이 정보 수정 실패: ${e.message}"
            )
        }
    }

    // SitterProfile 관련 유스케이스
    fun createSitter(command: SitterCommand.CreateSitter): SitterResult.CreateSitter {
        return try {
            // 사용자 customerType 확인 및 업데이트
            val user = userService.findById(command.userId)
                ?: return SitterResult.CreateSitter(
                    success = false,
                    message = "사용자를 찾을 수 없습니다",
                    sitterId = null
                )
            
            // customerType이 P만 있으면 SP로 업데이트
            if (user.customerType == "P") {
                userService.updateCustomerType(user.id, "SP")
            }
            
            val savedSitterProfile = sitterProfileService.createSitterProfile(
                userId = command.userId,
                introduction = command.introduction,
                experience = command.experience,
                hourlyRate = command.hourlyRate,
                availableAreas = command.availableAreas,
                certifications = command.certifications,
                careableAges = command.careableAges
            )
            
            SitterResult.CreateSitter(
                success = true,
                message = "시터 프로필 등록 성공",
                sitterId = savedSitterProfile.id
            )
        } catch (e: Exception) {
            SitterResult.CreateSitter(
                success = false,
                message = "시터 프로필 등록 실패: ${e.message}",
                sitterId = null
            )
        }
    }

    fun updateSitter(command: SitterCommand.UpdateSitter): SitterResult.UpdateSitter {
        return try {
            val sitterProfile = sitterProfileService.findById(command.sitterId)
                ?: return SitterResult.UpdateSitter(
                    success = false,
                    message = "시터 프로필을 찾을 수 없습니다"
                )
            
            sitterProfileService.updateSitterProfile(
                sitterProfile = sitterProfile,
                introduction = command.introduction,
                experience = command.experience,
                hourlyRate = command.hourlyRate,
                availableAreas = command.availableAreas,
                certifications = command.certifications,
                careableAges = command.careableAges
            )
            
            SitterResult.UpdateSitter(
                success = true,
                message = "시터 프로필 수정 성공"
            )
        } catch (e: Exception) {
            SitterResult.UpdateSitter(
                success = false,
                message = "시터 프로필 수정 실패: ${e.message}"
            )
        }
    }
    
    // ChildCare 조회 유스케이스
    fun getChildren(userId: Long): ChildResult.GetChildren {
        return try {
            val childCares = childCareService.findByUserId(userId)
            val childInfos = childCares.map { childCare ->
                ChildResult.ChildInfo(
                    childId = childCare.id,
                    childName = childCare.childName,
                    childBirthDate = childCare.childBirthDate,
                    childGender = childCare.childGender,
                    specialNotes = childCare.specialNotes
                )
            }
            
            ChildResult.GetChildren(
                success = true,
                children = childInfos // 빈 리스트도 정상 응답
            )
        } catch (e: Exception) {
            ChildResult.GetChildren(
                success = false,
                children = emptyList()
            )
        }
    }
    
    fun getChild(childId: Long): ChildResult.GetChild {
        return try {
            val childCare = childCareService.findById(childId)
            
            if (childCare == null) {
                return ChildResult.GetChild(
                    success = true, // 데이터가 없는 것은 정상 상황
                    child = null
                )
            }
            
            val childInfo = ChildResult.ChildInfo(
                childId = childCare.id,
                childName = childCare.childName,
                childBirthDate = childCare.childBirthDate,
                childGender = childCare.childGender,
                specialNotes = childCare.specialNotes
            )
            
            ChildResult.GetChild(
                success = true,
                child = childInfo
            )
        } catch (e: Exception) {
            ChildResult.GetChild(
                success = false,
                child = null
            )
        }
    }
    
    // SitterProfile 조회 유스케이스
    fun getSitterProfile(userId: Long): SitterResult.GetSitter {
        return try {
            val sitterProfile = sitterProfileService.findByUserId(userId)
            
            if (sitterProfile == null) {
                return SitterResult.GetSitter(
                    success = true, // 데이터가 없는 것은 정상 상황
                    sitter = null
                )
            }
            
            val sitterInfo = SitterResult.SitterInfo(
                sitterId = sitterProfile.id,
                introduction = sitterProfile.introduction,
                experience = sitterProfile.experience,
                hourlyRate = sitterProfile.hourlyRate,
                availableAreas = sitterProfile.availableAreas.split(","),
                certifications = sitterProfile.certifications?.split(","),
                careableAges = sitterProfile.careableAges.split(",")
            )
            
            SitterResult.GetSitter(
                success = true,
                sitter = sitterInfo
            )
        } catch (e: Exception) {
            SitterResult.GetSitter(
                success = false,
                sitter = null
            )
        }
    }
}