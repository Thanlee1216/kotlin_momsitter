package com.taehan.momsitter.users.domain.service.integration

import com.taehan.momsitter.users.domain.constant.TokenValidationResult
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.RefreshTokenRepository
import com.taehan.momsitter.users.domain.repository.UserRepository
import com.taehan.momsitter.users.domain.service.AuthService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@Transactional
class AuthServiceIntegrationTest {

    @Autowired
    private lateinit var authService: AuthService

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var refreshTokenRepository: RefreshTokenRepository

    @Autowired
    private lateinit var userService: com.taehan.momsitter.users.domain.service.UserService

    @Nested
    @DisplayName("[인증] 통합 테스트")
    inner class AuthenticationTest {

        @Test
        fun `사용자 인증 성공 테스트`() {
            // Given - UserService를 통해 사용자 생성 (비밀번호 자동 암호화)
            val user = User(
                name = "테스트사용자",
                birthDate = "19900101",
                gender = "M",
                loginId = "testuser",
                password = "Pass123!",
                email = "test@example.com",
                customerType = "P"
            )
            
            val savedUser = userService.createUser(user)

            // When
            val authenticatedUser = authService.authenticateUser("testuser", "Pass123!")

            // Then
            assertNotNull(authenticatedUser)
            assertEquals(savedUser.id, authenticatedUser!!.id)
            assertEquals("testuser", authenticatedUser.loginId)
        }

        @Test
        fun `사용자 인증 실패 - 잘못된 비밀번호 테스트`() {
            // Given
            val user = User(
                name = "테스트사용자",
                birthDate = "19900101",
                gender = "M",
                loginId = "testuser2",
                password = "Pass123!",
                email = "test2@example.com",
                customerType = "P"
            )
            userService.createUser(user)

            // When
            val authenticatedUser = authService.authenticateUser("testuser2", "WrongPass123!")

            // Then
            assertNull(authenticatedUser)
        }

        @Test
        fun `사용자 인증 실패 - 존재하지 않는 사용자 테스트`() {
            // When
            val authenticatedUser = authService.authenticateUser("nonexistent", "Pass123!")

            // Then
            assertNull(authenticatedUser)
        }
    }

    @Nested
    @DisplayName("[로그인/로그아웃] 통합 테스트")
    inner class LoginLogoutTest {

        @Test
        fun `로그인 토큰 생성 및 검증 통합 테스트`() {
            // Given
            val user = User(
                name = "로그인테스트",
                birthDate = "19900101",
                gender = "M",
                loginId = "logintest",
                password = "encodedPassword",
                email = "login@test.com",
                customerType = "P"
            )
            val savedUser = userRepository.save(user)
            val deviceId = "testDevice123"

            // When - 로그인 (토큰 생성)
            val (accessToken, refreshToken) = authService.login(savedUser, deviceId)

            // Then - 토큰 생성 확인
            assertNotNull(accessToken)
            assertNotNull(refreshToken)
            assertTrue(accessToken.isNotEmpty())
            assertTrue(refreshToken.isNotEmpty())

            // RefreshToken이 데이터베이스에 저장되었는지 확인
            val savedRefreshToken = refreshTokenRepository.findByRefreshToken(refreshToken)
            assertNotNull(savedRefreshToken)
            assertEquals(refreshToken, savedRefreshToken!!.refreshToken)
            assertEquals(deviceId, savedRefreshToken.deviceId)

            // AccessToken 검증
            val validationResult = authService.validateAccessToken(accessToken)
            assertEquals(TokenValidationResult.VALID, validationResult)
        }


        @Test
        fun `로그아웃 통합 테스트`() {
            // Given - 로그인 상태 생성
            val user = userRepository.save(User(
                name = "로그아웃테스트", birthDate = "19900101", gender = "M",
                loginId = "logout", password = "encoded", email = "logout@test.com", customerType = "P"
            ))
            val (_, refreshToken) = authService.login(user, "logoutDevice")

            // 로그인 상태 확인
            val beforeLogout = refreshTokenRepository.findByRefreshToken(refreshToken)
            assertNotNull(beforeLogout)

            // When - 로그아웃
            authService.logout(refreshToken)

            // Then - RefreshToken 삭제 확인
            val afterLogout = refreshTokenRepository.findByRefreshToken(refreshToken)
            assertNull(afterLogout)
        }
    }

    @Nested
    @DisplayName("[토큰 관리] 통합 테스트")
    inner class TokenManagementTest {

        @Test
        fun `리프레시 토큰 검증 통합 테스트`() {
            // Given
            val user = userRepository.save(User(
                name = "토큰테스트", birthDate = "19900101", gender = "M",
                loginId = "token", password = "encoded", email = "token@test.com", customerType = "P"
            ))
            val (_, refreshToken) = authService.login(user, "tokenDevice")

            // When & Then - 유효한 토큰 검증
            assertTrue(authService.validateRefreshToken(refreshToken))
            assertFalse(authService.isRefreshTokenExpired(refreshToken))

            // When & Then - 무효한 토큰 검증
            assertFalse(authService.validateRefreshToken("invalidToken"))
            assertTrue(authService.isRefreshTokenExpired("invalidToken"))
        }



        @Test
        fun `토큰 연장 기능 통합 테스트`() {
            // Given
            val user = userRepository.save(User(
                name = "연장테스트", birthDate = "19900101", gender = "M",
                loginId = "extend", password = "encoded", email = "extend@test.com", customerType = "P"
            ))
            val (_, refreshToken) = authService.login(user, "extendDevice")

            // 원본 만료시간 확인
            val originalToken = refreshTokenRepository.findByRefreshToken(refreshToken)
            assertNotNull(originalToken)
            val originalExpiresAt = originalToken!!.expiresAt

            // When - 토큰 연장과 함께 액세스 토큰 갱신
            val newAccessToken = authService.refreshTokensWithExtension(refreshToken)

            // Then
            assertNotNull(newAccessToken)

            // 연장된 만료시간 확인
            val extendedToken = refreshTokenRepository.findByRefreshToken(refreshToken)
            assertNotNull(extendedToken)
            assertTrue(extendedToken!!.expiresAt.isAfter(originalExpiresAt))
        }

        @Test
        fun `모든 디바이스 로그아웃 통합 테스트`() {
            // Given - 여러 디바이스로 로그인
            val user = userRepository.save(User(
                name = "전체로그아웃", birthDate = "19900101", gender = "M",
                loginId = "logoutall", password = "encoded", email = "all@test.com", customerType = "P"
            ))

            val (_, token1) = authService.login(user, "device1")
            val (_, token2) = authService.login(user, "device2")
            val (_, token3) = authService.login(user, "device3")

            // 3개 디바이스 로그인 확인
            assertNotNull(refreshTokenRepository.findByRefreshToken(token1))
            assertNotNull(refreshTokenRepository.findByRefreshToken(token2))
            assertNotNull(refreshTokenRepository.findByRefreshToken(token3))

            // When - 모든 디바이스 로그아웃
            authService.logoutAllDevices(user.id)

            // Then - 모든 RefreshToken 삭제 확인
            assertNull(refreshTokenRepository.findByRefreshToken(token1))
            assertNull(refreshTokenRepository.findByRefreshToken(token2))
            assertNull(refreshTokenRepository.findByRefreshToken(token3))
        }
    }
}