package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

data class Question(
    val id: String,
    val content: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

// DTO cho GET /api/v1/question_answers

data class GenerateQuestionRequest(
    @SerializedName("question_count") val questionCount: Int,
)

data class GenerateQuestionResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: GenerateQuestionResult?
)

data class GenerateQuestionResult(
    @SerializedName("questions") val questions: List<GeneratedQuestion>,
    @SerializedName("total_questions") val totalQuestions: Int
)

data class GeneratedQuestion(
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("question_content") val questionContent: String,
    @SerializedName("multiple_choices") val multipleChoices: List<String>,
    @SerializedName("correct_answer") val correctAnswer: Int,
    @SerializedName("question_explanation") val questionExplanation: String,
    @SerializedName("difficulty_level") val difficultyLevel: String
)

data class QuestionAnswerResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: QuestionAnswerResults
)

data class QuestionAnswerResults(
    @SerializedName("unit_id") val unitId: String,
    @SerializedName("unit_title") val unitTitle: String,
    @SerializedName("questions") val questions: List<QuestionDto>,
    @SerializedName("pagination") val pagination: Pagination?
)

data class QuestionDto(
    @SerializedName("ques_id") val id: Int,
    @SerializedName("ques_content") val content: String,
    @SerializedName("answers") val answers: List<AnswerDto>
)

data class AnswerDto(
    @SerializedName("ans_id") val id: Int,
    @SerializedName("ans_label") val label: String,
    @SerializedName("ans_content") val content: String,
    @SerializedName("is_correct") val isCorrect: Boolean
)

// DTO cho POST /api/v1/question_answers
data class SubmitAnswerRequest(
    @SerializedName("user_answer") val userAnswers: List<UserAnswer>
)

data class UserAnswer(
    @SerializedName("ques_id") val questionId: Int,
    @SerializedName("ans_id") val answerId: Int
)

data class SubmitAnswerResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: AnswerResult
)

data class AnswerResult(
    @SerializedName("total") val total: Int,
    @SerializedName("correct") val correct: Int,
    @SerializedName("score") val score: Int,
    @SerializedName("details") val details: List<AnswerDetail>
)

data class AnswerDetail(
    @SerializedName("ques_id") val questionId: Int,
    @SerializedName("user_ans_id") val userAnswerId: Int,
    @SerializedName("correct_ans_id") val correctAnswerId: Int,
    @SerializedName("is_correct") val isCorrect: Boolean
)