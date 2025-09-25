package com.taehan.momsitter.users.domain.service

import com.taehan.momsitter.users.domain.component.PasswordProvider
import com.taehan.momsitter.users.domain.component.TokenProvider
import com.taehan.momsitter.users.domain.constant.TokenValidationResult
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.mock

class AuthServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository
    
    @Mock
    private lateinit var tokenProvider: TokenProvider
    
    @Mock
    private lateinit var passwordProvider: PasswordProvider
    
    @InjectMocks
    private lateinit var authService: AuthService
    
    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `인증 성공 테스트`() {
        // Given
        val loginId = "testUser"
        val password = "Pass123!"
        val encodedPassword = "encodedPassword"
        val user = mock<User>()
        
        `when`(userRepository.findByLoginId(loginId)).thenReturn(user)
        `when`(user.password).thenReturn(encodedPassword)
        `when`(passwordProvider.matches(password, encodedPassword)).thenReturn(true)

        // When
        val result = authService.authenticateUser(loginId, password)

        // Then
        assertEquals(user, result)
        verify(userRepository).findByLoginId(loginId)
        verify(passwordProvider).matches(password, encodedPassword)
    }

    @Test
    fun `인증 실패 - 사용자 없음 테스트`() {
        // Given
        val loginId = "nonExistUser"
        val password = "Pass123!"
        
        `when`(userRepository.findByLoginId(loginId)).thenReturn(null)

        // When
        val result = authService.authenticateUser(loginId, password)

        // Then
        assertNull(result)
        verify(userRepository).findByLoginId(loginId)
    }

    @Test
    fun `인증 실패 - 비밀번호 불일치 테스트`() {
        // Given
        val loginId = "testUser"
        val password = "wrongPassword"
        val encodedPassword = "encodedPassword"
        val user = mock<User>()
        
        `when`(userRepository.findByLoginId(loginId)).thenReturn(user)
        `when`(user.password).thenReturn(encodedPassword)
        `when`(passwordProvider.matches(password, encodedPassword)).thenReturn(false)

        // When
        val result = authService.authenticateUser(loginId, password)

        // Then
        assertNull(result)
        verify(passwordProvider).matches(password, encodedPassword)
    }

    @Test
    fun `액세스 토큰 검증 테스트`() {
        // Given
        val token = "validToken"
        
        `when`(tokenProvider.validateAccessToken(token)).thenReturn(TokenValidationResult.VALID)

        // When
        val result = authService.validateAccessToken(token)

        // Then
        assertEquals(TokenValidationResult.VALID, result)
        verify(tokenProvider).validateAccessToken(token)
    }
    
    @Test
    fun `리프레시 토큰 검증 테스트`() {
        // Given
        val refreshToken = "validRefreshToken"
        
        `when`(tokenProvider.validateRefreshToken(refreshToken)).thenReturn(true)

        // When
        val result = authService.validateRefreshToken(refreshToken)

        // Then
        assertTrue(result)
        verify(tokenProvider).validateRefreshToken(refreshToken)
    }
    

}