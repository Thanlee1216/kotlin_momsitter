package com.taehan.momsitter.users.domain.component

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

@Component
class PasswordProviderImpl : PasswordProvider {
    
    private val passwordEncoder = BCryptPasswordEncoder()
    
    override fun encode(rawPassword: String): String {
        return passwordEncoder.encode(rawPassword)
    }
    
    override fun matches(rawPassword: String, encodedPassword: String): Boolean {
        return passwordEncoder.matches(rawPassword, encodedPassword)
    }
    
    override fun validatePasswordPolicy(password: String): Boolean {
        // 비밀번호 정책: 문자+숫자+특수문자, 7자리 이상
        if (password.length < 7) return false
        
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecialChar = password.any { !it.isLetterOrDigit() }
        
        return hasLetter && hasDigit && hasSpecialChar
    }
}