package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ResetPasswordRequest(
    @SerializedName("email") val email: String,
    @SerializedName("newPassword") val newPassword: String,
    @SerializedName("confirmPassword") val confirmPassword: String,
    @SerializedName("otp") val otp: String
)

data class ResetPasswordResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: ResetPasswordResults?
)

data class ResetPasswordResults(
    @SerializedName("message") val message: String
)
