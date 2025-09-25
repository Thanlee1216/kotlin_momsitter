package com.taehan.momsitter.users.domain.component

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class PasswordProviderImplTest {

    private val passwordProvider = PasswordProviderImpl()

    @Test
    fun `비밀번호 암호화 테스트`() {
        // Given
        val rawPassword = "Pass123!"

        // When
        val encodedPassword = passwordProvider.encode(rawPassword)

        // Then
        assertNotEquals(rawPassword, encodedPassword)
        assertTrue(encodedPassword.startsWith("\$2a\$"))
    }

    @Test
    fun `비밀번호 매칭 성공 테스트`() {
        // Given
        val rawPassword = "Pass123!"
        val encodedPassword = passwordProvider.encode(rawPassword)

        // When
        val matches = passwordProvider.matches(rawPassword, encodedPassword)

        // Then
        assertTrue(matches)
    }

    @Test
    fun `비밀번호 매칭 실패 테스트`() {
        // Given
        val rawPassword = "Pass123!"
        val wrongPassword = "Wrong123!"
        val encodedPassword = passwordProvider.encode(rawPassword)

        // When
        val matches = passwordProvider.matches(wrongPassword, encodedPassword)

        // Then
        assertFalse(matches)
    }

    @Test
    fun `비밀번호 정책 검증 - 성공 케이스`() {
        // Given
        val validPasswords = listOf(
            "Pass123!",
            "MyPwd7@",
            "Test1#abc",
            "Strong9$"
        )

        // When & Then
        validPasswords.forEach { password ->
            assertTrue(passwordProvider.validatePasswordPolicy(password), "Password should be valid: $password")
        }
    }

    @Test
    fun `비밀번호 정책 검증 - 실패 케이스`() {
        // Given
        val invalidPasswords = listOf(
            "short",           // 7자리 미만
            "password",        // 숫자, 특수문자 없음
            "PASSWORD123",     // 특수문자 없음
            "Pass!@#",         // 숫자 없음
            "123456!",         // 문자 없음
            ""                 // 빈 문자열
        )

        // When & Then
        invalidPasswords.forEach { password ->
            assertFalse(passwordProvider.validatePasswordPolicy(password), "Password should be invalid: $password")
        }
    }

    @Test
    fun `비밀번호 정책 - 경계값 테스트`() {
        // Given
        val sevenCharPassword = "Pass1!a"  // 정확히 7자리
        val sixCharPassword = "Pass1!"     // 6자리

        // When & Then
        assertTrue(passwordProvider.validatePasswordPolicy(sevenCharPassword))
        assertFalse(passwordProvider.validatePasswordPolicy(sixCharPassword))
    }
}