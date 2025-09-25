package com.taehan.momsitter.users.domain.component

import com.taehan.momsitter.users.domain.constant.TokenValidationResult
import com.taehan.momsitter.users.domain.model.RefreshToken
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.RefreshTokenRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.Mockito.`when`
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import java.time.LocalDateTime

/**
 * TokenProviderImpl은 RSA 키 파일이 필요하고 복잡한 초기화가 있어서
 * 실제 통합테스트에서 테스트하는 것이 적절합니다.
 * 여기서는 기본적인 로직만 테스트합니다.
 */
class TokenProviderImplTest {

    @Mock
    private lateinit var refreshTokenRepository: RefreshTokenRepository
    
    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `리프레시 토큰 검증 - 유효한 토큰 테스트`() {
        // Given
        val token = "validToken"
        val refreshToken = mock<RefreshToken>()
        `when`(refreshToken.expiresAt).thenReturn(LocalDateTime.now().plusDays(1))
        `when`(refreshTokenRepository.findByRefreshToken(token)).thenReturn(refreshToken)
        
        val tokenProvider = TokenProviderImpl(refreshTokenRepository)

        // When
        val isValid = tokenProvider.validateRefreshToken(token)

        // Then
        assertTrue(isValid)
    }
    
    @Test
    fun `리프레시 토큰 검증 - 만료된 토큰 테스트`() {
        // Given
        val token = "expiredToken"
        val refreshToken = mock<RefreshToken>()
        `when`(refreshToken.expiresAt).thenReturn(LocalDateTime.now().minusDays(1))
        `when`(refreshTokenRepository.findByRefreshToken(token)).thenReturn(refreshToken)
        
        val tokenProvider = TokenProviderImpl(refreshTokenRepository)

        // When
        val isValid = tokenProvider.validateRefreshToken(token)

        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `리프레시 토큰 검증 - 존재하지 않는 토큰 테스트`() {
        // Given
        val token = "nonExistentToken"
        `when`(refreshTokenRepository.findByRefreshToken(token)).thenReturn(null)
        
        val tokenProvider = TokenProviderImpl(refreshTokenRepository)

        // When
        val isValid = tokenProvider.validateRefreshToken(token)

        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `리프레시 토큰에서 사용자 ID 추출 테스트`() {
        // Given
        val token = "validToken"
        val expectedUserId = 123L
        val refreshToken = mock<RefreshToken>()
        `when`(refreshToken.userId).thenReturn(expectedUserId)
        `when`(refreshToken.expiresAt).thenReturn(LocalDateTime.now().plusDays(1))
        `when`(refreshTokenRepository.findByRefreshToken(token)).thenReturn(refreshToken)
        
        val tokenProvider = TokenProviderImpl(refreshTokenRepository)

        // When
        val userId = tokenProvider.getUserIdFromRefreshToken(token)

        // Then
        assertEquals(expectedUserId, userId)
    }
}