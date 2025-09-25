package com.taehan.momsitter.users.domain.component

interface PasswordProvider {
    fun encode(rawPassword: String): String
    fun matches(rawPassword: String, encodedPassword: String): Boolean
    fun validatePasswordPolicy(password: String): Boolean
}