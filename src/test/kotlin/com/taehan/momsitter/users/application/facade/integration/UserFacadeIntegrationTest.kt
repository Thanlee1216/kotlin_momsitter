package com.taehan.momsitter.users.application.facade.integration

import com.taehan.momsitter.users.application.dto.request.ChildCommand
import com.taehan.momsitter.users.application.dto.request.SitterCommand
import com.taehan.momsitter.users.application.dto.request.UserCommand
import com.taehan.momsitter.users.application.facade.UserFacade
import com.taehan.momsitter.users.domain.model.ChildCare
import com.taehan.momsitter.users.domain.model.SitterProfile
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.ChildCareRepository
import com.taehan.momsitter.users.domain.repository.RefreshTokenRepository
import com.taehan.momsitter.users.domain.repository.SitterProfileRepository
import com.taehan.momsitter.users.domain.repository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@Transactional
class UserFacadeIntegrationTest {

    @Autowired
    private lateinit var userFacade: UserFacade

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var childCareRepository: ChildCareRepository

    @Autowired
    private lateinit var sitterProfileRepository: SitterProfileRepository

    @Autowired
    private lateinit var refreshTokenRepository: RefreshTokenRepository

    @Nested
    @DisplayName("[사용자 관리] 통합 테스트")
    inner class UserManagementTest {

        @Test
        fun `사용자 생성부터 조회까지 전체 플로우 테스트`() {
            // Given
            val createCommand = UserCommand.CreateUser(
                name = "김테스트",
                birthDate = "19900101",
                gender = "M",
                loginId = "testuser123",
                password = "Pass123!",
                email = "test@example.com",
                customerType = "P"
            )

            // When - 사용자 생성
            val createResult = userFacade.createUser(createCommand)

            // Then - 생성 결과 검증
            assertTrue(createResult.success)
            assertEquals("사용자 생성 성공", createResult.message)
            assertNotNull(createResult.userId)

            // When - 생성된 사용자 조회
            val getResult = userFacade.getUser(createResult.userId!!)

            // Then - 조회 결과 검증
            assertTrue(getResult.success)
            assertNotNull(getResult.user)
            val userInfo = getResult.user!!
            assertEquals("김테스트", userInfo.name)
            assertEquals("P", userInfo.customerType)

            // 데이터베이스에서 직접 확인
            val userId = createResult.userId!!
            val savedUser = userRepository.findById(userId)
            assertNotNull(savedUser)
            assertEquals("testuser123", savedUser!!.loginId)
            assertNotEquals("Pass123!", savedUser.password) // 암호화되어 저장됨
        }

        @Test
        fun `사용자 정보 수정 통합 테스트`() {
            // Given - 사용자 생성
            val user = User(
                name = "원본이름",
                birthDate = "19900101",
                gender = "M",
                loginId = "testuser",
                password = "encodedPassword",
                email = "original@test.com",
                customerType = "P"
            )
            val savedUser = userRepository.save(user)

            val updateCommand = UserCommand.UpdateUser(
                id = savedUser.id,
                name = "수정된이름",
                email = "updated@test.com"
            )

            // When
            val result = userFacade.updateUser(updateCommand)

            // Then
            assertTrue(result.success)
            assertEquals("사용자 수정 성공", result.message)

            // 데이터베이스에서 직접 확인
            val updatedUser = userRepository.findById(savedUser.id)
            assertNotNull(updatedUser)
            assertEquals("수정된이름", updatedUser!!.name)
            assertEquals("updated@test.com", updatedUser.email)
        }

        @Test
        fun `로그인 통합 테스트`() {
            // Given - 사용자 생성 (실제 비밀번호 암호화)
            val createCommand = UserCommand.CreateUser(
                name = "로그인테스트",
                birthDate = "19900101",
                gender = "M",
                loginId = "logintest",
                password = "Pass123!",
                email = "login@test.com",
                customerType = "P"
            )
            userFacade.createUser(createCommand)

            val loginCommand = UserCommand.LoginUser(
                loginId = "logintest",
                password = "Pass123!",
                deviceId = "testDevice"
            )

            // When
            val result = userFacade.login(loginCommand)

            // Then
            assertTrue(result.success)
            assertEquals("로그인 성공", result.message)
            assertNotNull(result.user)
            assertNotNull(result.accessToken)
            assertNotNull(result.refreshToken)

            // RefreshToken이 데이터베이스에 저장되었는지 확인
            val savedRefreshToken = refreshTokenRepository.findByRefreshToken(result.refreshToken!!)
            assertNotNull(savedRefreshToken)
        }
    }

    @Nested
    @DisplayName("[아이 정보 관리] 통합 테스트")
    inner class ChildCareManagementTest {

        @Test
        fun `아이 정보 등록부터 조회까지 전체 플로우 테스트`() {
            // Given - 부모 사용자 생성
            val user = User(
                name = "부모사용자",
                birthDate = "19850101",
                gender = "M",
                loginId = "parent123",
                password = "encodedPassword",
                email = "parent@test.com",
                customerType = "P"
            )
            val savedUser = userRepository.save(user)

            val createChildCommand = ChildCommand.CreateChild(
                userId = savedUser.id,
                childName = "김아이",
                childBirthDate = "20150301",
                childGender = "M",
                specialNotes = "알레르기: 견과류"
            )

            // When - 아이 정보 등록
            val createResult = userFacade.createChild(createChildCommand)

            // Then - 등록 결과 검증
            assertTrue(createResult.success)
            assertEquals("아이 정보 등록 성공", createResult.message)
            assertNotNull(createResult.childId)

            // When - 아이 목록 조회
            val getChildrenResult = userFacade.getChildren(savedUser.id)

            // Then - 조회 결과 검증
            assertTrue(getChildrenResult.success)
            assertEquals(1, getChildrenResult.children.size)
            assertEquals("김아이", getChildrenResult.children[0].childName)
            assertEquals("20150301", getChildrenResult.children[0].childBirthDate)
            assertEquals("M", getChildrenResult.children[0].childGender)
            assertEquals("알레르기: 견과류", getChildrenResult.children[0].specialNotes)

            // 데이터베이스에서 직접 확인
            val savedChildCares = childCareRepository.findByUserId(savedUser.id)
            assertEquals(1, savedChildCares.size)
            assertEquals("김아이", savedChildCares[0].childName)
        }

        @Test
        fun `시터가 아이 정보 등록 시 customerType 업데이트 테스트`() {
            // Given - 시터 사용자 생성
            val user = User(
                name = "시터사용자",
                birthDate = "19900101",
                gender = "F",
                loginId = "sitter123",
                password = "encodedPassword",
                email = "sitter@test.com",
                customerType = "S"
            )
            val savedUser = userRepository.save(user)

            val createChildCommand = ChildCommand.CreateChild(
                userId = savedUser.id,
                childName = "시터아이",
                childBirthDate = "20160101",
                childGender = "F",
                specialNotes = null
            )

            // When
            val result = userFacade.createChild(createChildCommand)

            // Then
            assertTrue(result.success)

            // customerType이 SP로 변경되었는지 확인
            val updatedUser = userRepository.findById(savedUser.id)
            assertNotNull(updatedUser)
            assertEquals("SP", updatedUser!!.customerType)
        }

        @Test
        fun `아이 정보 수정 통합 테스트`() {
            // Given - 아이 정보 생성
            val user = userRepository.save(User(
                name = "부모", birthDate = "19850101", gender = "M",
                loginId = "parent", password = "encoded", email = "parent@test.com", customerType = "P"
            ))

            val childCare = ChildCare(
                userId = user.id,
                childName = "원본이름",
                childBirthDate = "20150101",
                childGender = "M",
                specialNotes = "원본특이사항"
            )
            val savedChildCare = childCareRepository.save(childCare)

            val updateCommand = ChildCommand.UpdateChild(
                userId = user.id,
                childId = savedChildCare.id,
                childName = "수정된이름",
                childBirthDate = null,
                childGender = null,
                specialNotes = "수정된특이사항"
            )

            // When
            val result = userFacade.updateChild(updateCommand)

            // Then
            assertTrue(result.success)
            assertEquals("아이 정보 수정 성공", result.message)

            // 데이터베이스에서 직접 확인
            val updatedChildCare = childCareRepository.findById(savedChildCare.id)
            assertNotNull(updatedChildCare)
            assertEquals("수정된이름", updatedChildCare!!.childName)
            assertEquals("20150101", updatedChildCare.childBirthDate) // 변경되지 않음
            assertEquals("수정된특이사항", updatedChildCare.specialNotes)
        }
    }

    @Nested
    @DisplayName("[시터 프로필 관리] 통합 테스트")
    inner class SitterProfileManagementTest {

        @Test
        fun `시터 프로필 등록부터 조회까지 전체 플로우 테스트`() {
            // Given - 사용자 생성
            val user = User(
                name = "시터사용자",
                birthDate = "19900101",
                gender = "F",
                loginId = "sitter123",
                password = "encodedPassword",
                email = "sitter@test.com",
                customerType = "S"
            )
            val savedUser = userRepository.save(user)

            val createSitterCommand = SitterCommand.CreateSitter(
                userId = savedUser.id,
                introduction = "안녕하세요! 경력 3년의 전문 시터입니다.",
                experience = "3년간 유치원에서 근무",
                hourlyRate = 15000,
                availableAreas = listOf("강남구", "서초구"),
                certifications = listOf("보육교사 2급"),
                careableAges = listOf("0-2세", "3-5세")
            )

            // When - 시터 프로필 등록
            val createResult = userFacade.createSitter(createSitterCommand)

            // Then - 등록 결과 검증
            assertTrue(createResult.success)
            assertEquals("시터 프로필 등록 성공", createResult.message)
            assertNotNull(createResult.sitterId)

            // When - 시터 프로필 조회
            val getSitterResult = userFacade.getSitterProfile(savedUser.id)

            // Then - 조회 결과 검증
            assertTrue(getSitterResult.success)
            assertNotNull(getSitterResult.sitter)
            val sitterInfo = getSitterResult.sitter!!
            assertEquals("안녕하세요! 경력 3년의 전문 시터입니다.", sitterInfo.introduction)
            assertEquals(15000, sitterInfo.hourlyRate)
            assertEquals(listOf("강남구", "서초구"), sitterInfo.availableAreas)
            assertEquals(listOf("보육교사 2급"), sitterInfo.certifications)

            // 데이터베이스에서 직접 확인
            val savedSitterProfile = sitterProfileRepository.findByUserId(savedUser.id)
            assertNotNull(savedSitterProfile)
            assertEquals("3년간 유치원에서 근무", savedSitterProfile!!.experience)
        }

        @Test
        fun `부모가 시터 프로필 등록 시 customerType 업데이트 테스트`() {
            // Given - 부모 사용자 생성
            val user = User(
                name = "부모사용자",
                birthDate = "19850101",
                gender = "M",
                loginId = "parent123",
                password = "encodedPassword",
                email = "parent@test.com",
                customerType = "P"
            )
            val savedUser = userRepository.save(user)

            val createSitterCommand = SitterCommand.CreateSitter(
                userId = savedUser.id,
                introduction = "부모이지만 시터도 하고 싶어요",
                experience = "육아 경험 5년",
                hourlyRate = 12000,
                availableAreas = listOf("송파구"),
                certifications = null,
                careableAges = listOf("3-5세")
            )

            // When
            val result = userFacade.createSitter(createSitterCommand)

            // Then
            assertTrue(result.success)

            // customerType이 SP로 변경되었는지 확인
            val updatedUser = userRepository.findById(savedUser.id)
            assertNotNull(updatedUser)
            assertEquals("SP", updatedUser!!.customerType)
        }

        @Test
        fun `시터 프로필 수정 통합 테스트`() {
            // Given - 시터 프로필 생성
            val user = userRepository.save(User(
                name = "시터", birthDate = "19900101", gender = "F",
                loginId = "sitter", password = "encoded", email = "sitter@test.com", customerType = "S"
            ))

            val sitterProfile = SitterProfile(
                userId = user.id,
                introduction = "원본소개",
                experience = "원본경력",
                hourlyRate = 10000,
                availableAreas = "원본지역",
                certifications = "원본자격증",
                careableAges = "원본연령대"
            )
            val savedSitterProfile = sitterProfileRepository.save(sitterProfile)

            val updateCommand = SitterCommand.UpdateSitter(
                userId = user.id,
                sitterId = savedSitterProfile.id,
                introduction = "수정된소개",
                experience = null,
                hourlyRate = 20000,
                availableAreas = listOf("수정된지역"),
                certifications = null,
                careableAges = null
            )

            // When
            val result = userFacade.updateSitter(updateCommand)

            // Then
            assertTrue(result.success)
            assertEquals("시터 프로필 수정 성공", result.message)

            // 데이터베이스에서 직접 확인
            val updatedSitterProfile = sitterProfileRepository.findById(savedSitterProfile.id)
            assertNotNull(updatedSitterProfile)
            assertEquals("수정된소개", updatedSitterProfile!!.introduction)
            assertEquals("원본경력", updatedSitterProfile.experience) // 변경되지 않음
            assertEquals(20000, updatedSitterProfile.hourlyRate)
            assertEquals("수정된지역", updatedSitterProfile.availableAreas)
        }
    }

    @Nested
    @DisplayName("[복합 시나리오] 통합 테스트")
    inner class ComplexScenarioTest {

        @Test
        fun `사용자가 부모와 시터 역할을 모두 하는 시나리오 테스트`() {
            // Given - 일반 사용자 생성
            val createUserCommand = UserCommand.CreateUser(
                name = "김복합",
                birthDate = "19880101",
                gender = "F",
                loginId = "complex123",
                password = "Pass123!",
                email = "complex@test.com",
                customerType = "P"
            )

            // When & Then - 1단계: 사용자 생성
            val userResult = userFacade.createUser(createUserCommand)
            assertTrue(userResult.success)
            val userId = userResult.userId!!

            // When & Then - 2단계: 아이 정보 등록 (P 상태 유지)
            val createChildCommand = ChildCommand.CreateChild(
                userId = userId,
                childName = "내아이",
                childBirthDate = "20180101",
                childGender = "F",
                specialNotes = null
            )
            val childResult = userFacade.createChild(createChildCommand)
            assertTrue(childResult.success)

            // customerType이 여전히 P인지 확인
            var currentUser = userRepository.findById(userId)
            assertEquals("P", currentUser!!.customerType)

            // When & Then - 3단계: 시터 프로필 등록 (P → SP 변경)
            val createSitterCommand = SitterCommand.CreateSitter(
                userId = userId,
                introduction = "아이도 키우고 시터도 해요",
                experience = "육아 경험 풍부",
                hourlyRate = 18000,
                availableAreas = listOf("강남구", "서초구", "송파구"),
                certifications = listOf("보육교사 2급", "응급처치 자격증"),
                careableAges = listOf("0-2세", "3-5세", "6-8세")
            )
            val sitterResult = userFacade.createSitter(createSitterCommand)
            assertTrue(sitterResult.success)

            // customerType이 SP로 변경되었는지 확인
            currentUser = userRepository.findById(userId)
            assertEquals("SP", currentUser!!.customerType)

            // When & Then - 4단계: 전체 정보 조회 및 검증
            val getUserResult = userFacade.getUser(userId)
            assertTrue(getUserResult.success)
            assertEquals("SP", getUserResult.user!!.customerType)

            val getChildrenResult = userFacade.getChildren(userId)
            assertTrue(getChildrenResult.success)
            assertEquals(1, getChildrenResult.children.size)
            assertEquals("내아이", getChildrenResult.children[0].childName)

            val getSitterResult = userFacade.getSitterProfile(userId)
            assertTrue(getSitterResult.success)
            val finalSitterInfo = getSitterResult.sitter!!
            assertEquals("아이도 키우고 시터도 해요", finalSitterInfo.introduction)
            assertEquals(18000, finalSitterInfo.hourlyRate)
        }

        @Test
        fun `데이터가 없는 경우 빈 결과 반환 테스트`() {
            // Given - 사용자만 생성 (아이 정보, 시터 프로필 없음)
            val user = User(
                name = "빈사용자",
                birthDate = "19900101",
                gender = "M",
                loginId = "empty123",
                password = "encodedPassword",
                email = "empty@test.com",
                customerType = "P"
            )
            val savedUser = userRepository.save(user)

            // When & Then - 아이 목록 조회 (빈 배열)
            val getChildrenResult = userFacade.getChildren(savedUser.id)
            assertTrue(getChildrenResult.success)
            assertTrue(getChildrenResult.children.isEmpty())

            // When & Then - 시터 프로필 조회 (null)
            val getSitterResult = userFacade.getSitterProfile(savedUser.id)
            assertTrue(getSitterResult.success)
            assertNull(getSitterResult.sitter)
        }
    }
}