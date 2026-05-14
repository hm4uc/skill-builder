package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

data class Flashcard(
    @SerializedName("id") val id: String,
    @SerializedName("question") val front: String? = "",
    @SerializedName("answer") val back: String? ="",
    @SerializedName("unit_id") val unitId: String? = null,
)

// Cac DTO cho request/response cua flashcard
data class GenerateFlashcardResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: GenerateFlashcardData
)
data class GenerateFlashcardData(
    @SerializedName("unit_name") val unitName: String,
    @SerializedName("data") val data: List<FlashcardFromGeneration>
)
data class FlashcardFromGeneration(
    @SerializedName("id") val id: String,
    @SerializedName("question") val question: String,
    @SerializedName("answer") val answer: String
)


data class FlashcardCreateResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: FlashcardCreateData
)
data class FlashcardCreateData(
    @SerializedName("data") val data: FlashcardCreateResult
)
data class FlashcardCreateResult(
    @SerializedName("flashcard_id") val id: String,
    @SerializedName("fc_question") val question: String,
    @SerializedName("fc_answer") val answer: String,
    @SerializedName("unit") val unit: FlashcardUnit
)
data class FlashcardUnit(
    @SerializedName("unit_id") val unitId: String
)
data class FlashcardCreateRequest(
    @SerializedName("unitId") val unitId: String,
    @SerializedName("question") val front: String,
    @SerializedName("answer") val back: String,
)

data class FlashcardUpdateRequest(
    @SerializedName("unitId") val unitId: String,
    @SerializedName("question") val front: String,
    @SerializedName("answer") val back: String,
)

data class FlashcardUpdateResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: FlashcardUpdateResult
)
data class FlashcardUpdateResult(
    @SerializedName("message") val message: String
)

data class FlashcardListResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: FlashcardListData
)

data class FlashcardListData(
    @SerializedName("data") val flashcards: List<Flashcard>
)

