package com.taehan.momsitter.users.interfaces.presentation.controller

import com.taehan.momsitter.users.application.facade.UserFacade
import com.taehan.momsitter.users.interfaces.presentation.converter.UserWebConverter
import com.taehan.momsitter.users.interfaces.presentation.dto.request.ChildRequest
import com.taehan.momsitter.users.interfaces.presentation.dto.request.SitterRequest
import com.taehan.momsitter.users.interfaces.presentation.dto.request.UserRequest
import com.taehan.momsitter.users.interfaces.presentation.dto.response.*
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "USER", description = "유저 API")
@RestController
@RequestMapping("/api/users")
class UserController(
    private val userFacade: UserFacade,
    private val userWebConverter: UserWebConverter
) {

    @Operation(summary = "회원가입", description = "사용자를 생성합니다.")
    @PostMapping
    fun createUser(
        @RequestBody request: UserRequest.CreateUser
    ): ResponseEntity<UserResponse.CreateUser> {
        val command = userWebConverter.toCreateUserCommand(request)
        val result = userFacade.createUser(command)

        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toCreateUserResponse(result))
        } else {
            return ResponseEntity.badRequest().build()
        }
    }

    @Operation(summary = "로그인", description = "토큰을 발행하고 사용자 정보를 리턴합니다.")
    @PostMapping("/login")
    fun login(
        @RequestBody request: UserRequest.LoginUser,
        @RequestHeader("User-Agent", required = false) userAgent: String?,
        response: HttpServletResponse
    ): ResponseEntity<UserResponse.Login> {
        val command = userWebConverter.toLoginCommand(request, userAgent ?: "unknown")
        val result = userFacade.login(command)
        
        if (result.success) {
            setAccessTokenCookie(response, result.accessToken!!)
            setRefreshTokenCookie(response, result.refreshToken!!)
            return ResponseEntity.ok(userWebConverter.toLoginResponse(result))
        } else {
            return ResponseEntity.badRequest().build()
        }
    }

    @Operation(summary = "로그아웃", description = "사용자의 토큰을 제거합니다.")
    @PostMapping("/logout")
    fun logout(
        request: HttpServletRequest,
        response: HttpServletResponse
    ): ResponseEntity<UserResponse.Logout> {
        val refreshToken = getRefreshTokenFromCookie(request)
        val result = userFacade.logout(refreshToken)
        
        clearCookies(response)
        
        return ResponseEntity.ok(userWebConverter.toLogoutResponse(result))
    }

    @Operation(summary = "내 정보 보기", description = "사용자의 정보를 조회합니다.")
    @GetMapping("/{id}")
    fun getUser(
        @PathVariable id: Long
    ): ResponseEntity<UserResponse.GetUser> {
        val result = userFacade.getUser(id)
        
        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toGetUserResponse(result))
        } else {
            return ResponseEntity.notFound().build() // 사용자 없음은 404가 적절
        }
    }

    @Operation(summary = "내 정보 업데이트", description = "사용자의 정보를 수정합니다.")
    @PutMapping("/{id}")
    fun updateUser(
        @PathVariable id: Long,
        @RequestBody request: UserRequest.UpdateUser
    ): ResponseEntity<UserResponse.UpdateUser> {
        val command = userWebConverter.toUpdateUserCommand(id, request)
        val result = userFacade.updateUser(command)
        
        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toUpdateUserResponse(result))
        } else {
            return ResponseEntity.badRequest().build()
        }
    }

    @Operation(summary = "부모로 활동하기 - 아이 정보 등록", description = "아이의 정보를 등록합니다.")
    @PostMapping("/{id}/child")
    fun createChild(
        @PathVariable id: Long,
        @RequestBody request: ChildRequest.CreateChild
    ): ResponseEntity<ChildResponse.CreateChild> {
        val command = userWebConverter.toCreateChildCommand(id, request)
        val result = userFacade.createChild(command)

        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toCreateChildResponse(result))
        } else {
            return ResponseEntity.badRequest().build()
        }
    }

    @Operation(summary = "시터로 활동하기 - 시터 프로필 등록", description = "시터 프로필을 생성합니다.")
    @PostMapping("/{id}/sitter")
    fun createSitterProfile(
        @PathVariable id: Long,
        @RequestBody request: SitterRequest.CreateSitter
    ): ResponseEntity<SitterResponse.CreateSitter> {
        val command = userWebConverter.toCreateSitterCommand(id, request)
        val result = userFacade.createSitter(command)

        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toCreateSitterResponse(result))
        } else {
            return ResponseEntity.badRequest().build()
        }
    }

    @Operation(summary = "아이 정보 수정", description = "등록된 아이의 정보를 수정합니다.")
    @PutMapping("/{userId}/child/{childId}")
    fun updateChild(
        @PathVariable userId: Long,
        @PathVariable childId: Long,
        @RequestBody request: ChildRequest.UpdateChild
    ): ResponseEntity<ChildResponse.UpdateChild> {
        val command = userWebConverter.toUpdateChildCommand(userId, childId, request)
        val result = userFacade.updateChild(command)

        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toUpdateChildResponse(result))
        } else {
            return ResponseEntity.badRequest().build()
        }
    }

    @Operation(summary = "시터 프로필 수정", description = "시터 프로필 정보를 수정합니다.")
    @PutMapping("/{userId}/sitter/{sitterId}")
    fun updateSitterProfile(
        @PathVariable userId: Long,
        @PathVariable sitterId: Long,
        @RequestBody request: SitterRequest.UpdateSitter
    ): ResponseEntity<SitterResponse.UpdateSitter> {
        val command = userWebConverter.toUpdateSitterCommand(userId, sitterId, request)
        val result = userFacade.updateSitter(command)

        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toUpdateSitterResponse(result))
        } else {
            return ResponseEntity.badRequest().build()
        }
    }

    @Operation(summary = "아이 정보 조회", description = "사용자의 아이 정보 목록을 조회합니다.")
    @GetMapping("/{userId}/children")
    fun getChildren(
        @PathVariable userId: Long
    ): ResponseEntity<ChildResponse.GetChildren> {
        val result = userFacade.getChildren(userId)
        
        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toGetChildrenResponse(result))
        } else {
            return ResponseEntity.internalServerError().build()
        }
    }

    @Operation(summary = "아이 정보 상세 조회", description = "특정 아이의 상세 정보를 조회합니다.")
    @GetMapping("/{userId}/child/{childId}")
    fun getChild(
        @PathVariable userId: Long,
        @PathVariable childId: Long
    ): ResponseEntity<ChildResponse.GetChild> {
        val result = userFacade.getChild(childId)
        
        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toGetChildResponse(result))
        } else {
            return ResponseEntity.internalServerError().build()
        }
    }

    @Operation(summary = "시터 프로필 조회", description = "사용자의 시터 프로필을 조회합니다.")
    @GetMapping("/{userId}/sitter")
    fun getSitterProfile(
        @PathVariable userId: Long
    ): ResponseEntity<SitterResponse.GetSitter> {
        val result = userFacade.getSitterProfile(userId)
        
        if (result.success) {
            return ResponseEntity.ok(userWebConverter.toGetSitterResponse(result))
        } else {
            return ResponseEntity.internalServerError().build()
        }
    }
    
    private fun setAccessTokenCookie(response: HttpServletResponse, token: String) {
        val cookie = Cookie("access_token", token).apply {
            isHttpOnly = false
            secure = false
            path = "/"
            maxAge = 30 * 60
        }
        response.addCookie(cookie)
    }

    private fun setRefreshTokenCookie(response: HttpServletResponse, token: String) {
        val cookie = Cookie("refresh_token", token).apply {
            isHttpOnly = true
            secure = false
            path = "/"
            maxAge = 7 * 24 * 60 * 60
        }
        response.addCookie(cookie)
    }

    private fun getRefreshTokenFromCookie(request: HttpServletRequest): String? {
        return request.cookies?.find { it.name == "refresh_token" }?.value
    }

    private fun clearCookies(response: HttpServletResponse) {
        val accessCookie = Cookie("access_token", "").apply {
            isHttpOnly = false
            secure = false
            path = "/"
            maxAge = 0
        }
        
        val refreshCookie = Cookie("refresh_token", "").apply {
            isHttpOnly = true
            secure = false
            path = "/"
            maxAge = 0
        }
        
        response.addCookie(accessCookie)
        response.addCookie(refreshCookie)
    }
}