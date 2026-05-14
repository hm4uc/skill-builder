package com.example.skillbuilder.data.remote.dto

// test
import com.google.gson.annotations.SerializedName

data class HelloResponse(
    @SerializedName("Hello") val message: String
)