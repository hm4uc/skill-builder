package com.example.skillbuilder.data.remote.dto

data class AuthUrlResponse(
    val code: Int,
    val message: String,
    val results: AuthUrlResults
)

data class AuthUrlResults(
    val data: AuthUrlData
)

data class AuthUrlData(
    val url: String,
    val code_verifier: String
)

data class GoogleCodeRequest(
    val code: String,
    val code_verifier: String
)

data class AuthResponse(
    val code: Int,
    val message: String,
    val results: AuthResults
)

data class AuthResults(
    val data: LoginGoogleResponse
)

data class LoginGoogleResponse(
    val accessToken: String,
    val refreshToken: String,
    val userId: String?,
    val username: String?,
    val email: String?,
    val isNew: Boolean
)