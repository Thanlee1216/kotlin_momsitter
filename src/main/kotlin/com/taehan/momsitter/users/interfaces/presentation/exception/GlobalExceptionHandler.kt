package com.taehan.momsitter.users.interfaces.presentation.exception

import com.taehan.momsitter.users.domain.exception.AuthenticationRequiredException
import com.taehan.momsitter.users.domain.exception.TokenExpiredException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(basePackages = ["com.taehan.momsitter.users.interfaces.presentation.controller"])
class GlobalExceptionHandler {

    @ExceptionHandler(TokenExpiredException::class)
    fun handleTokenExpired(e: TokenExpiredException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ErrorResponse(
                code = "TOKEN_EXPIRED",
                message = e.message ?: "토큰이 만료되었습니다"
            ))
    }

    @ExceptionHandler(AuthenticationRequiredException::class)
    fun handleAuthenticationRequired(e: AuthenticationRequiredException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ErrorResponse(
                code = "AUTHENTICATION_REQUIRED",
                message = e.message ?: "인증이 필요합니다"
            ))
    }
}

data class ErrorResponse(
    val code: String,
    val message: String
)