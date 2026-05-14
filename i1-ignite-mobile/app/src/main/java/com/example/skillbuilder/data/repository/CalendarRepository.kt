package com.example.skillbuilder.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.skillbuilder.data.model.LearningPlan
import com.example.skillbuilder.data.remote.dto.Goal
import com.example.skillbuilder.data.remote.dto.UnitInfo
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.ExperimentalTime
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.example.skillbuilder.service.NotificationScheduler
import com.example.skillbuilder.data.local.preferences.UserPreferences
import kotlinx.coroutines.flow.first
import com.example.skillbuilder.data.local.datastore.CalendarDataStore
import kotlinx.coroutines.flow.Flow

@Singleton
class CalendarRepository @Inject constructor(
    private val goalRepository: GoalRepository,
    private val calendarDataStore: CalendarDataStore, // Inject CalendarDataStore
    // Inject ApplicationContext để khởi tạo NotificationScheduler
    @ApplicationContext private val context: Context
) {

    /**
     * Lấy tất cả các unit có lịch học từ tất cả các goal của người dùng.
     * Hàm này sẽ:
     * 1. Lấy danh sách tóm tắt tất cả các goal.
     * 2. Với mỗi goal, gọi API để lấy chi tiết (bao gồm skills và units).
     * 3. Trích xuất tất cả các unit từ tất cả các skill của tất cả các goal.
     * 4. Lọc ra những unit có thông tin ngày học (`planDate`).
     * 5. Chuyển đổi UnitInfo thành một mô hình dữ liệu sạch hơn (LearningPlan).
     * @return Result chứa danh sách LearningPlan hoặc một Exception.
     */
    private val notificationScheduler = NotificationScheduler(context)
    private val userPreferences = UserPreferences(context)

    // Flow để UI lắng nghe trực tiếp từ cache
    @RequiresApi(Build.VERSION_CODES.O)
    val allScheduledUnits: Flow<List<LearningPlan>> = calendarDataStore.cachedLearningPlans

    // Hàm để làm mới dữ liệu từ API và cập nhật cache
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun refreshScheduledUnitsFromApi(): Result<Unit> {
        return try {
            val goalsSummaries = goalRepository.goals.first()
            val detailedGoals: List<Goal> = coroutineScope {
                goalsSummaries.map { summary ->
                    async {
                        goalRepository.getCachedGoalDetail(summary.id)
                            ?: goalRepository.fetchGoalDetail(summary.id).getOrNull()
                    }
                }.awaitAll().mapNotNull { it }
            }

            val scheduledUnits = detailedGoals
                .flatMap { it.skills }
                .flatMap { it.units }
                .filter { !it.planDate.isNullOrBlank() }

            val learningPlans = scheduledUnits.mapNotNull { unit ->
                val parentGoal = detailedGoals.find { goal ->
                    goal.skills.any { skill -> skill.units.any { u -> u.id == unit.id } }
                }
                mapToLearningPlan(unit, parentGoal?.title ?: "Unknown Course")
            }.sortedBy { it.startDateTime }

            // Lưu vào DataStore
            calendarDataStore.saveLearningPlans(learningPlans)
            scheduleAllNotifications(learningPlans)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun scheduleAllNotifications(learningPlans: List<LearningPlan>) {
        if (userPreferences.areNotificationsEnabled()) {
            learningPlans.forEach { plan ->
                if (!plan.isCompleted && plan.startDateTime.isAfter(LocalDateTime.now())) {
                    notificationScheduler.scheduleNotificationsForPlan(plan)
                }
            }
        }
    }


//    @RequiresApi(Build.VERSION_CODES.O)
//    private suspend fun fetchAllLearningPlans(): Result<List<LearningPlan>> {
//        return try {
//            // Lấy danh sách tóm tắt tất cả các goals
//            // .first() sẽ lấy giá trị hiện tại từ cache và hoàn thành.
//            val goalsSummaries = goalRepository.goals.first()
//
//            val detailedGoals: List<Goal> = coroutineScope {
//                goalsSummaries.map { summary ->
//                    // Sử dụng cache trước, nếu không có mới gọi API
//                    async {
//                        goalRepository.getCachedGoalDetail(summary.id)
//                            ?: goalRepository.fetchGoalDetail(summary.id).getOrNull()
//                    }
//                }.awaitAll()
//                    .mapNotNull { it } // Lọc ra những goal không fetch được
//            }
//
//            // 3. & 4. Trích xuất và lọc các units có lịch học
//            val scheduledUnits = detailedGoals
//                .flatMap { it.skills } // Lấy tất cả skills từ tất cả goals
//                .flatMap { it.units }  // Lấy tất cả units từ tất cả skills
//                .filter { !it.planDate.isNullOrBlank() }
//            // Chỉ giữ lại các unit có ngày học
//
//            // 5. Chuyển đổi thành LearningPlan và sắp xếp
//            val learningPlans = scheduledUnits.mapNotNull { unit ->
//                // Tìm goal tương ứng để lấy tên khóa học
//                val parentGoal = detailedGoals.find { goal ->
//                    goal.skills.any { skill ->
//                        skill.units.any { u -> u.id == unit.id }
//                    }
//                }
//                mapToLearningPlan(unit, parentGoal?.title ?: "Unknown Course")
//            }.sortedBy { it.startDateTime } // Sắp xếp theo thời gian bắt đầu
//            Result.success(learningPlans)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }

//    @RequiresApi(Build.VERSION_CODES.O)
//    suspend fun getAllScheduledUnits(): Result<List<LearningPlan>> {
//        val plansResult = fetchAllLearningPlans()
//        if (plansResult.isSuccess) {
//            val learningPlans = plansResult.getOrNull() ?: emptyList()
//            // Chỉ lên lịch nếu công tắc tổng đang bật
//            if (userPreferences.areNotificationsEnabled()) {
//                learningPlans.forEach { plan ->
//                    if (!plan.isCompleted && plan.startDateTime.isAfter(LocalDateTime.now())) {
//                        notificationScheduler.scheduleNotificationsForPlan(plan)
//                    }
//                }
//            }
//        }
//        return plansResult
//    }

    /**
     * Lên lịch lại tất cả các thông báo cho các buổi học trong tương lai.
     * Hàm này sẽ được gọi khi người dùng bật lại công tắc tổng.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun rescheduleAllFutureNotifications() {
        val learningPlans = allScheduledUnits.first()
        scheduleAllNotifications(learningPlans)
    }

    /**
     * Hủy tất cả các thông báo đã được lên lịch.
     * Hàm này sẽ được gọi khi người dùng tắt công tắc tổng.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun cancelAllNotifications() {
        val learningPlans = allScheduledUnits.first()
        learningPlans.forEach { plan ->
            notificationScheduler.cancelNotificationsForPlan(plan)
        }
    }

    /**
     * Lấy một số lượng giới hạn các unit sắp diễn ra.
     * @param limit Số lượng unit muốn lấy.
     * @return Danh sách LearningPlan.
     */
    @OptIn(ExperimentalTime::class)
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getUpcomingUnits(limit: Int): List<LearningPlan> {
        return try {
            val allPlans = allScheduledUnits.first()
            val now = LocalDateTime.now()
            allPlans
                .filter { !it.isCompleted && it.startDateTime.isAfter(now) }
                .sortedBy { it.startDateTime }
                .take(limit)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Helper function để chuyển đổi từ UnitInfo (DTO) sang LearningPlan (Model).
     * Model là lớp dữ liệu sạch, chỉ chứa những gì UI cần, giúp tầng UI không phụ thuộc vào cấu trúc API.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun mapToLearningPlan(unit: UnitInfo, courseTitle: String): LearningPlan? {
        return try {
            val date = LocalDate.parse(unit.planDate, DateTimeFormatter.ISO_LOCAL_DATE)
            val startTime = unit.startTime?.let { LocalTime.parse(it) } ?: LocalTime.MIDNIGHT
            val endTime = unit.endTime?.let { LocalTime.parse(it) }

            LearningPlan(
                unitId = unit.id,
                unitName = unit.name,
                courseName = courseTitle,
                startDateTime = LocalDateTime.of(date, startTime),
                endDateTime = LocalDateTime.of(date, endTime),
                isCompleted = unit.isCompleted ?: false
            )
        } catch (e: DateTimeParseException) {
            e.printStackTrace()
            null
        }
    }

    suspend fun clearCache() {
        calendarDataStore.clearCache()
    }
}