package com.example.skillbuilder.data.remote.api

import com.example.skillbuilder.data.remote.dto.AuthResponse
import com.example.skillbuilder.data.remote.dto.AuthUrlResponse
import com.example.skillbuilder.data.remote.dto.FlashcardCreateRequest
import com.example.skillbuilder.data.remote.dto.FlashcardCreateResponse
import com.example.skillbuilder.data.remote.dto.FlashcardListResponse
import com.example.skillbuilder.data.remote.dto.HelloResponse
import com.example.skillbuilder.data.remote.dto.LoginRequest
import com.example.skillbuilder.data.remote.dto.LoginResponse
import com.example.skillbuilder.data.remote.dto.RegisterRequest
import com.example.skillbuilder.data.remote.dto.RegisterResponse
import com.example.skillbuilder.data.remote.dto.GoogleCodeRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import com.example.skillbuilder.data.remote.dto.GoalDetailResponse
import com.example.skillbuilder.data.remote.dto.GoalsListResponse
import com.example.skillbuilder.data.remote.dto.ForgotPasswordRequest
import com.example.skillbuilder.data.remote.dto.ForgotPasswordResponse
import com.example.skillbuilder.data.remote.dto.QuestionAnswerResponse
import com.example.skillbuilder.data.remote.dto.ResetPasswordRequest
import com.example.skillbuilder.data.remote.dto.ResetPasswordResponse
import com.example.skillbuilder.data.remote.dto.SubmitAnswerRequest
import com.example.skillbuilder.data.remote.dto.SubmitAnswerResponse
import com.example.skillbuilder.data.remote.dto.FlashcardUpdateRequest
import com.example.skillbuilder.data.remote.dto.FlashcardUpdateResponse
import retrofit2.http.DELETE
import retrofit2.http.PATCH
import com.example.skillbuilder.data.remote.dto.UserProfileResponse
import com.example.skillbuilder.data.remote.dto.UpdateProfileRequest
import com.example.skillbuilder.data.remote.dto.UpdateProfileResponse
import com.example.skillbuilder.data.remote.dto.GeneratePlanRequest
import com.example.skillbuilder.data.remote.dto.GeneratePlanResponse
import com.example.skillbuilder.data.remote.dto.GenerateQuestionRequest
import com.example.skillbuilder.data.remote.dto.GenerateUnitContentResponse
import com.example.skillbuilder.data.remote.dto.UnitDetailResponse
import com.example.skillbuilder.data.remote.dto.DeleteGoalResponse
import com.example.skillbuilder.data.remote.dto.FeedbackCreateRequest
import com.example.skillbuilder.data.remote.dto.FeedbackCreateResponse
import com.example.skillbuilder.data.remote.dto.FeedbackItem
import com.example.skillbuilder.data.remote.dto.GenerateFlashcardResponse
import retrofit2.http.Query
import com.example.skillbuilder.data.remote.dto.RefreshTokenRequest
import com.example.skillbuilder.data.remote.dto.LoginData

// ApiService interface for Retrofit
interface ApiService {
    @POST("api/v1/auth/register")
    suspend fun registerUser(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("api/v1/auth/login")
    suspend fun loginUser(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/user_profile/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<LoginData>

    @GET("/api/v1/auth/google/login/mobile")
    suspend fun getGoogleAuthUrl(): Response<AuthUrlResponse>

    @POST("/api/v1/auth/google/redirect/mobile")
    suspend fun sendGoogleAuthCode(@Body request: GoogleCodeRequest): Response<AuthResponse>

    @POST("api/v1/ai/generate-plan")
    suspend fun generatePlan(@Body request: GeneratePlanRequest): Response<GeneratePlanResponse>

    @GET("api/v1/learning-goals")
    suspend fun getLearningGoals(): Response<GoalsListResponse>

    @GET("api/v1/learning-goals/{id}")
    suspend fun getLearningGoalDetail(@Path("id") goalId: String): Response<GoalDetailResponse>

    @DELETE("api/v1/learning-goals/{id}")
    suspend fun deleteLearningGoal(@Path("id") goalId: String): Response<DeleteGoalResponse>

    @POST("api/v1/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<ForgotPasswordResponse>

    @POST("api/v1/auth/reset-password")
    suspend fun resetPassword(
        @Query("platform") platform: String,
        @Body request: ResetPasswordRequest
    ): Response<ResetPasswordResponse>

    // Unit related endpoints
    @POST("api/v1/ai/generate-unit-text/{unit_id}")
    suspend fun generateUnitContent(
        @Path("unit_id") unitId: String,
    ): Response<GenerateUnitContentResponse>

    @GET("api/v1/units/{id}")
    suspend fun getUnitDetail(@Path("id") unitId: String): Response<UnitDetailResponse>

    // Question and answer related endpoints
    @POST("api/v1/ai/generate-unit-question/{unit_id}")
    suspend fun generateUnitQuestions(
        @Path("unit_id") unitId: String,
        @Body request: GenerateQuestionRequest
    ): Response<QuestionAnswerResponse>

    @GET("api/v1/question_answers/{unit_id}")
    suspend fun getQuestionByUnit(
        @Path("unit_id") unitId: String,
    ): Response<QuestionAnswerResponse>

    @POST("api/v1/question_answers/{unit_id}")
    suspend fun submitAnswers(
        @Path("unit_id") unitId: String,
        @Body request: SubmitAnswerRequest
    ): Response<SubmitAnswerResponse>


    // Flashcard related endpoints
    @POST("api/v1/ai/generate-unit-flashcard/{unit_id}")
    suspend fun generateFlashcardsForUnit(
        @Path("unit_id") unitId: String
    ): Response<GenerateFlashcardResponse>

    @POST("api/v1/flashcard")
    suspend fun createFlashcard(@Body request: FlashcardCreateRequest): Response<FlashcardCreateResponse>

    @PATCH("api/v1/flashcard/{id}")
    suspend fun updateFlashcard(
        @Path("id") flashcardId: String,
        @Body request: FlashcardUpdateRequest
    ): Response<FlashcardUpdateResponse>

    @DELETE("api/v1/flashcard/{id}")
    suspend fun deleteFlashcard(
        @Path("id") flashcardId: String
    ): Response<Void>

    @GET("api/v1/flashcard/unit/{unitId}")
    suspend fun getFlashcardsByUnit(
        @Path("unitId") unitId: String,
    ): Response<FlashcardListResponse>


    // User profile related endpoints
    @GET("api/v1/user_profile")
    suspend fun getUserProfile(): Response<UserProfileResponse>

    @POST("api/v1/user_profile")
    suspend fun updateUserProfile(@Body request: UpdateProfileRequest): Response<UpdateProfileResponse>

    // Feedback related endpoints
    @POST("api/v1/feedback")
    suspend fun createFeedback(@Body request: FeedbackCreateRequest): Response<FeedbackCreateResponse>

    @GET("api/v1/feedback/my-feedback")
    suspend fun getMyFeedback(): Response<List<FeedbackItem>>

    // test
    @GET("/")
    suspend fun getHelloMessage(): Response<HelloResponse>
}
