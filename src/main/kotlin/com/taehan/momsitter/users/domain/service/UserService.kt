package com.taehan.momsitter.users.domain.service

import com.taehan.momsitter.users.domain.component.PasswordProvider
import com.taehan.momsitter.users.domain.model.User
import com.taehan.momsitter.users.domain.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordProvider: PasswordProvider
) {
    
    fun createUser(user: User): User {
        // login_id 중복 검사
        if (userRepository.findByLoginId(user.loginId) != null) {
            throw IllegalArgumentException("이미 존재하는 로그인 ID입니다: ${user.loginId}")
        }
        
        // 비밀번호 정책 검증
        if (!passwordProvider.validatePasswordPolicy(user.password)) {
            throw IllegalArgumentException("비밀번호는 문자+숫자+특수문자 조합으로 7자리 이상이어야 합니다")
        }
        
        // 비밀번호 암호화
        user.encodePassword(passwordProvider.encode(user.password))
        return userRepository.save(user)
    }

    fun findById(id: Long): User? {
        return userRepository.findById(id)
    }
    
    fun updateCustomerType(userId: Long, customerType: String): User? {
        val user = userRepository.findById(userId) ?: return null
        user.updateCustomerType(customerType)
        return userRepository.save(user)
    }
    
    fun updateUser(user: User, name: String?, email: String?): User {
        user.updateUserInfo(name, email)
        return userRepository.save(user)
    }
}