package com.example.skillbuilder.data.model

import java.time.LocalDateTime

// Lớp Model đại diện cho một buổi học trong lịch
data class LearningPlan(
    val unitId: String,
    val unitName: String,
    val courseName: String,
    val startDateTime: LocalDateTime,
    val endDateTime: LocalDateTime,
    val isCompleted: Boolean
)