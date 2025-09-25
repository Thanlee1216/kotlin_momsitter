package com.taehan.momsitter.users.domain.constant

enum class TokenValidationResult {
    VALID,      // 유효한 토큰
    EXPIRED,    // 만료된 토큰
    INVALID     // 잘못된 토큰
}