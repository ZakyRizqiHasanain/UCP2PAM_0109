package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@kotlinx.serialization.Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@kotlinx.serialization.Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@kotlinx.serialization.Serializable
data class UserInfo(
    val id: String,
    val username: String,
    val email: String? = null
)

@kotlinx.serialization.Serializable
data class RegisterResponse(
    val message: String,
    val data: UserInfo? = null
)

@kotlinx.serialization.Serializable
data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserInfo
)

@kotlinx.serialization.Serializable
data class ValidationErrorItem(
    val msg: String = ""
)

@Serializable
data class ApiErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)