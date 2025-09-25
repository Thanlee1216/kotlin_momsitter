package com.taehan.momsitter.users.domain.service

import com.taehan.momsitter.users.domain.component.PasswordProvider
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.mock

class UserServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository
    
    @Mock
    private lateinit var passwordProvider: PasswordProvider
    
    @InjectMocks
    private lateinit var userService: UserService
    
    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `사용자 생성 성공 테스트`() {
        // Given
        val user = mock<User>()
        val encodedPassword = "encodedPassword"
        
        `when`(user.password).thenReturn("Pass123!")
        `when`(passwordProvider.validatePasswordPolicy("Pass123!")).thenReturn(true)
        `when`(passwordProvider.encode("Pass123!")).thenReturn(encodedPassword)
        `when`(userRepository.save(user)).thenReturn(user)

        // When
        userService.createUser(user)

        // Then
        verify(passwordProvider).validatePasswordPolicy("Pass123!")
        verify(passwordProvider).encode("Pass123!")
        verify(user).encodePassword(encodedPassword)
        verify(userRepository).save(user)
    }

    @Test
    fun `비밀번호 정책 위반 시 예외 발생 테스트`() {
        // Given
        val user = mock<User>()
        
        `when`(user.password).thenReturn("weak")
        `when`(passwordProvider.validatePasswordPolicy("weak")).thenReturn(false)

        // When & Then
        assertThrows<IllegalArgumentException> {
            userService.createUser(user)
        }
    }

    @Test
    fun `사용자 조회 테스트`() {
        // Given
        val userId = 1L
        val user = mock<User>()
        
        `when`(userRepository.findById(userId)).thenReturn(user)

        // When
        userService.findById(userId)

        // Then
        verify(userRepository).findById(userId)
    }

    @Test
    fun `사용자 정보 업데이트 테스트`() {
        // Given
        val user = mock<User>()
        val name = "새이름"
        val email = "new@email.com"
        
        `when`(userRepository.save(user)).thenReturn(user)

        // When
        userService.updateUser(user, name, email)

        // Then
        verify(user).updateUserInfo(name, email)
        verify(userRepository).save(user)
    }
}