package com.taehan.momsitter.users.application.facade

import com.taehan.momsitter.users.application.converter.UserDomainConverter
import com.taehan.momsitter.users.application.dto.request.UserCommand
import com.taehan.momsitter.users.application.dto.request.ChildCommand
import com.taehan.momsitter.users.application.dto.request.SitterCommand
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.model.ChildCare
import com.taehan.momsitter.users.domain.model.SitterProfile
import com.taehan.momsitter.users.domain.service.AuthService
import com.taehan.momsitter.users.domain.service.UserService
import com.taehan.momsitter.users.domain.service.ChildCareService
import com.taehan.momsitter.users.domain.service.SitterProfileService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.Mockito.never
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.mock

class UserFacadeTest {

    @Mock
    private lateinit var authService: AuthService
    
    @Mock
    private lateinit var userService: UserService
    
    @Mock
    private lateinit var childCareService: ChildCareService
    
    @Mock
    private lateinit var sitterProfileService: SitterProfileService
    
    @Mock
    private lateinit var userDomainConverter: UserDomainConverter
    
    @InjectMocks
    private lateinit var userFacade: UserFacade
    
    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `로그인 성공 테스트`() {
        // Given
        val command = UserCommand.LoginUser("testUser", "password", "device1")
        val user = mock<User>()
        val tokens = Pair("accessToken", "refreshToken")
        
        `when`(authService.authenticateUser("testUser", "password")).thenReturn(user)
        `when`(authService.login(user, "device1")).thenReturn(tokens)
        `when`(userDomainConverter.toLoginResult(true, "로그인 성공", user, "accessToken", "refreshToken")).thenReturn(mock())

        // When
        userFacade.login(command)

        // Then
        verify(authService).authenticateUser("testUser", "password")
        verify(authService).login(user, "device1")
    }

    @Test
    fun `로그인 실패 테스트`() {
        // Given
        val command = UserCommand.LoginUser("testUser", "wrongPassword", "device1")
        
        `when`(authService.authenticateUser("testUser", "wrongPassword")).thenReturn(null)
        `when`(userDomainConverter.toLoginResult(false, "로그인 실패", null, null, null)).thenReturn(mock())

        // When
        userFacade.login(command)

        // Then
        verify(authService).authenticateUser("testUser", "wrongPassword")
        verify(authService, never()).login(any(), any())
    }

    @Test
    fun `사용자 생성 성공 테스트`() {
        // Given
        val command = UserCommand.CreateUser("김사용자", "19900101", "M", "user123", "Pass123!", "user@test.com", "P")
        val user = mock<User>()
        val savedUser = mock<User>()
        
        `when`(userDomainConverter.toUser(command)).thenReturn(user)
        `when`(userService.createUser(user)).thenReturn(savedUser)
        `when`(userDomainConverter.toCreateUserResult(true, "사용자 생성 성공", savedUser)).thenReturn(mock())

        // When
        userFacade.createUser(command)

        // Then
        verify(userService).createUser(user)
    }

    @Test
    fun `사용자 조회 성공 테스트`() {
        // Given
        val userId = 1L
        val user = mock<User>()
        
        `when`(userService.findById(userId)).thenReturn(user)
        `when`(userDomainConverter.toGetUserResult(true, user)).thenReturn(mock())

        // When
        userFacade.getUser(userId)

        // Then
        verify(userService).findById(userId)
    }
    
    @Test
    fun `사용자 수정 성공 테스트`() {
        // Given
        val command = UserCommand.UpdateUser(1L, "새이름", "new@email.com")
        val user = mock<User>()
        
        `when`(userService.findById(1L)).thenReturn(user)
        `when`(userService.updateUser(user, "새이름", "new@email.com")).thenReturn(user)
        `when`(userDomainConverter.toUpdateUserResult(true, "사용자 수정 성공")).thenReturn(mock())

        // When
        userFacade.updateUser(command)

        // Then
        verify(userService).findById(1L)
        verify(userService).updateUser(user, "새이름", "new@email.com")
    }
    
    @Test
    fun `아이 정보 등록 성공 테스트`() {
        // Given
        val command = ChildCommand.CreateChild(1L, "김아이", "20150301", "M", "알레르기: 견과류")
        val user = mock<User>()
        val childCare = mock<ChildCare>()
        
        `when`(user.customerType).thenReturn("P")
        `when`(userService.findById(1L)).thenReturn(user)
        `when`(childCareService.createChildCare(1L, "김아이", "20150301", "M", "알레르기: 견과류")).thenReturn(childCare)
        `when`(childCare.id).thenReturn(1L)

        // When
        userFacade.createChild(command)

        // Then
        verify(userService).findById(1L)
        verify(childCareService).createChildCare(1L, "김아이", "20150301", "M", "알레르기: 견과류")
    }
    
    @Test
    fun `아이 정보 등록 시 customerType 업데이트 테스트`() {
        // Given
        val command = ChildCommand.CreateChild(1L, "김아이", "20150301", "M", null)
        val user = mock<User>()
        val childCare = mock<ChildCare>()
        
        `when`(user.customerType).thenReturn("S")
        `when`(user.id).thenReturn(1L)
        `when`(userService.findById(1L)).thenReturn(user)
        `when`(userService.updateCustomerType(1L, "SP")).thenReturn(user)
        `when`(childCareService.createChildCare(1L, "김아이", "20150301", "M", null)).thenReturn(childCare)
        `when`(childCare.id).thenReturn(1L)

        // When
        userFacade.createChild(command)

        // Then
        verify(userService).updateCustomerType(1L, "SP")
    }
    
    @Test
    fun `시터 프로필 등록 성공 테스트`() {
        // Given
        val command = SitterCommand.CreateSitter(1L, "안녕하세요", "3년 경력", 15000, listOf("강남구"), null, listOf("0-2세"))
        val user = mock<User>()
        val sitterProfile = mock<SitterProfile>()
        
        `when`(user.customerType).thenReturn("P")
        `when`(userService.findById(1L)).thenReturn(user)
        `when`(sitterProfileService.createSitterProfile(1L, "안녕하세요", "3년 경력", 15000, listOf("강남구"), null, listOf("0-2세"))).thenReturn(sitterProfile)
        `when`(sitterProfile.id).thenReturn(1L)

        // When
        userFacade.createSitter(command)

        // Then
        verify(userService).findById(1L)
        verify(sitterProfileService).createSitterProfile(1L, "안녕하세요", "3년 경력", 15000, listOf("강남구"), null, listOf("0-2세"))
    }
    
    @Test
    fun `시터 프로필 등록 시 customerType 업데이트 테스트`() {
        // Given
        val command = SitterCommand.CreateSitter(1L, "안녕하세요", "3년 경력", 15000, listOf("강남구"), null, listOf("0-2세"))
        val user = mock<User>()
        val sitterProfile = mock<SitterProfile>()
        
        `when`(user.customerType).thenReturn("P")
        `when`(user.id).thenReturn(1L)
        `when`(userService.findById(1L)).thenReturn(user)
        `when`(userService.updateCustomerType(1L, "SP")).thenReturn(user)
        `when`(sitterProfileService.createSitterProfile(1L, "안녕하세요", "3년 경력", 15000, listOf("강남구"), null, listOf("0-2세"))).thenReturn(sitterProfile)
        `when`(sitterProfile.id).thenReturn(1L)

        // When
        userFacade.createSitter(command)

        // Then
        verify(userService).updateCustomerType(1L, "SP")
    }
    
    @Test
    fun `아이 정보 수정 성공 테스트`() {
        // Given
        val command = ChildCommand.UpdateChild(1L, 1L, "수정된이름", null, null, null)
        val childCare = mock<ChildCare>()
        
        `when`(childCareService.findById(1L)).thenReturn(childCare)
        `when`(childCareService.updateChildCare(childCare, "수정된이름", null, null, null)).thenReturn(childCare)

        // When
        userFacade.updateChild(command)

        // Then
        verify(childCareService).findById(1L)
        verify(childCareService).updateChildCare(childCare, "수정된이름", null, null, null)
    }
    
    @Test
    fun `시터 프로필 수정 성공 테스트`() {
        // Given
        val command = SitterCommand.UpdateSitter(1L, 1L, "수정된소개", null, null, null, null, null)
        val sitterProfile = mock<SitterProfile>()
        
        `when`(sitterProfileService.findById(1L)).thenReturn(sitterProfile)
        `when`(sitterProfileService.updateSitterProfile(sitterProfile, "수정된소개", null, null, null, null, null)).thenReturn(sitterProfile)

        // When
        userFacade.updateSitter(command)

        // Then
        verify(sitterProfileService).findById(1L)
        verify(sitterProfileService).updateSitterProfile(sitterProfile, "수정된소개", null, null, null, null, null)
    }
    
    @Test
    fun `아이 목록 조회 성공 테스트`() {
        // Given
        val userId = 1L
        val childCare1 = mock<ChildCare>()
        val childCare2 = mock<ChildCare>()
        
        `when`(childCare1.id).thenReturn(1L)
        `when`(childCare1.childName).thenReturn("아이1")
        `when`(childCare1.childBirthDate).thenReturn("20150301")
        `when`(childCare1.childGender).thenReturn("M")
        `when`(childCare1.specialNotes).thenReturn(null)
        
        `when`(childCare2.id).thenReturn(2L)
        `when`(childCare2.childName).thenReturn("아이2")
        `when`(childCare2.childBirthDate).thenReturn("20160301")
        `when`(childCare2.childGender).thenReturn("F")
        `when`(childCare2.specialNotes).thenReturn("알레르기")
        
        `when`(childCareService.findByUserId(userId)).thenReturn(listOf(childCare1, childCare2))

        // When
        userFacade.getChildren(userId)

        // Then
        verify(childCareService).findByUserId(userId)
    }
    
    @Test
    fun `시터 프로필 조회 성공 테스트`() {
        // Given
        val userId = 1L
        val sitterProfile = mock<SitterProfile>()
        
        `when`(sitterProfile.id).thenReturn(1L)
        `when`(sitterProfile.introduction).thenReturn("안녕하세요")
        `when`(sitterProfile.experience).thenReturn("3년 경력")
        `when`(sitterProfile.hourlyRate).thenReturn(15000)
        `when`(sitterProfile.availableAreas).thenReturn("강남구,서초구")
        `when`(sitterProfile.certifications).thenReturn("보육교사 2급")
        `when`(sitterProfile.careableAges).thenReturn("0-2세,3-5세")
        
        `when`(sitterProfileService.findByUserId(userId)).thenReturn(sitterProfile)

        // When
        userFacade.getSitterProfile(userId)

        // Then
        verify(sitterProfileService).findByUserId(userId)
    }
}