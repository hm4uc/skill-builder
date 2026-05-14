package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ForgotPasswordRequest(
    @SerializedName("email") val email: String,
    @SerializedName("platform") val platform: String = "mobile"

)

data class ForgotPasswordResponse(
    @SerializedName("message") val message: String
)