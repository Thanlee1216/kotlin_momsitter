package com.taehan.momsitter.users.domain.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "USERS")
class User(
    name: String,
    birthDate: String,
    gender: String,
    loginId: String,
    password: String,
    email: String,
    customerType: String
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    val id: Long = 0 // 사용자 고유 ID

    @Column(name = "name", nullable = false)
    var name: String = name // 사용자 이름 (예: "김사용자")
        protected set

    @Column(name = "birth_date", nullable = false, length = 8)
    var birthDate: String = birthDate // 생년월일 (YYYYMMDD 형식, 예: "19900101")
        protected set

    @Column(name = "gender", nullable = false, length = 1)
    var gender: String = gender // 성별 (M: 남자, W: 여자)
        protected set

    @Column(name = "login_id", nullable = false)
    var loginId: String = loginId // 로그인 ID (예: "user123")
        protected set

    @Column(name = "password", nullable = false)
    var password: String = password // 비밀번호 (암호화된 상태로 저장)
        protected set

    @Column(name = "email", nullable = false)
    var email: String = email // 이메일 주소 (예: "user@example.com")
        protected set

    @Column(name = "customer_type", nullable = false, length = 2)
    var customerType: String = customerType // 고객 타입 (S: 시터, P: 부모, SP: 시터+부모)
        protected set

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now() // 가입일시
        protected set

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now() // 수정일시
        protected set

    // SitterProfile과 ChildCare와의 관계는 Repository를 통해 처리

    // RefreshToken과의 관계는 Repository를 통해 처리
    
    fun updateCustomerType(newCustomerType: String) {
        this.customerType = newCustomerType
        this.updatedAt = LocalDateTime.now()
    }
    
    fun updateUserInfo(name: String?, email: String?) {
        name?.let { this.name = it }
        email?.let { this.email = it }
        this.updatedAt = LocalDateTime.now()
    }
    
    fun encodePassword(encodedPassword: String) {
        this.password = encodedPassword
        this.updatedAt = LocalDateTime.now()
    }
}