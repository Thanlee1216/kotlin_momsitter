package com.taehan.momsitter.users.interfaces.presentation.interceptor

import com.taehan.momsitter.users.domain.constant.TokenValidationResult
import com.taehan.momsitter.users.domain.exception.AuthenticationRequiredException
import com.taehan.momsitter.users.domain.exception.TokenExpiredException
import com.taehan.momsitter.users.domain.service.AuthService
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor

@Component
class JwtInterceptor(
    private val authService: AuthService
) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        
        val requestPath = request.requestURI
        if (isPublicPath(requestPath)) {
            return true
        }
        
        val accessToken = getAccessTokenFromCookie(request)
        val refreshToken = getRefreshTokenFromCookie(request)

        // 두 토큰이 모두 없으면 인증 요구
        if (accessToken == null && refreshToken == null) {
            throw AuthenticationRequiredException("로그인이 필요합니다")
        }

        // Access Token 검증
        if (accessToken != null) {
            when (authService.validateAccessToken(accessToken)) {
                TokenValidationResult.VALID -> {
                    return true
                }
                TokenValidationResult.EXPIRED -> {
                    if (refreshToken != null) {
                        // Refresh Token도 만료되었는지 확인
                        if (authService.isRefreshTokenExpired(refreshToken)) {
                            // 두 토큰 모두 만료 - 로그아웃 요구
                            clearExpiredCookies(response)
                            throw TokenExpiredException("세션이 만료되었습니다. 다시 로그인해주세요")
                        }
                        
                        // Access Token 갱신 + Refresh Token 연장
                        val newAccessToken = authService.refreshTokensWithExtension(refreshToken)
                        
                        if (newAccessToken != null) {
                            setAccessTokenCookie(response, newAccessToken)
                            return true
                        } else {
                            clearExpiredCookies(response)
                            throw TokenExpiredException("토큰 갱신에 실패했습니다. 다시 로그인해주세요")
                        }
                    } else {
                        // Access Token은 만료되었는데 Refresh Token이 없음
                        throw AuthenticationRequiredException("로그인이 필요합니다")
                    }
                }
                TokenValidationResult.INVALID -> {
                    // 잘못된 토큰
                    throw AuthenticationRequiredException("잘못된 인증 정보입니다")
                }
            }
        }
        
        // Access Token이 없는 경우
        throw AuthenticationRequiredException("로그인이 필요합니다")
    }
    
    private fun isPublicPath(path: String): Boolean {
        val publicPaths = listOf(
            "/api/users/login",
            "/api/users/logout",
            "/v3/api-docs",
            "/swagger-ui",
            "/swagger-resources",
            "/webjars"
        )
        return publicPaths.any { path.startsWith(it) }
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
    
    private fun clearExpiredCookies(response: HttpServletResponse) {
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
    
    private fun getAccessTokenFromCookie(request: HttpServletRequest): String? {
        return request.cookies?.find { it.name == "access_token" }?.value
    }
    
    private fun getRefreshTokenFromCookie(request: HttpServletRequest): String? {
        return request.cookies?.find { it.name == "refresh_token" }?.value
    }
}