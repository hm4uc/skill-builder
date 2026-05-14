package com.example.skillbuilder.data.repository

import android.util.Log
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.Goal
import com.example.skillbuilder.data.remote.dto.GeneratePlanRequest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.skillbuilder.data.remote.dto.GoalSummary
import com.example.skillbuilder.data.local.datastore.GoalDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/*
    khi gọi API:
    Repository gọi phương thức trên ApiService
    Retrofit chuyển đổi lời gọi này thành HTTP request
    Retrofit chuyển HTTP request này cho OkHttpClient để thực hiện
    OkHttpClient xử lý request qua chuỗi interceptors (AuthInterceptor)
    Mỗi interceptor có thể sửa đổi request (thêm header)
    Request cuối cùng được gửi đến server
    Phản hồi đi theo chiều ngược lại qua các interceptors và về lại Repository
 */

@Singleton
class GoalRepository @Inject constructor(
    private val apiService: ApiService,
    private val goalDataStore: GoalDataStore,
    private val unitRepository: UnitRepository,
    private val qnaRepository: QnARepository,
    private val flashcardRepository: FlashcardRepository,
    private val feedbackRepository: FeedbackRepository
) {
    // Tạo một Mutex để đảm bảo các thao tác ghi và xóa không bị xung đột với việc làm mới
    private val dataMutex = Mutex()

    // goals giờ sẽ là một Flow đọc trực tiếp từ DataStore
    val goals: Flow<List<GoalSummary>> = goalDataStore.cachedGoals

    private val _goalDetails = MutableStateFlow<Map<String, Goal>>(emptyMap())
    val goalDetails: StateFlow<Map<String, Goal>> = _goalDetails

    suspend fun generatePlan(
        title: String,
        level: String?,
        estimateHours: Int,
        description: String?
    ): Result<Goal> {
        return try {
            val request = GeneratePlanRequest(title, level ?: "", estimateHours, description ?: "")
            val response = apiService.generatePlan(request)

            if (response.isSuccessful) {
                val goalData = response.body()?.results
                if (goalData != null) {
                    refreshGoalsFromApi()
                    Result.success(goalData)
                } else {
                    Result.failure(Exception("Không nhận được dữ liệu từ server"))
                }
            } else {
                // Xử lý các mã lỗi cụ thể
                when (response.code()) {
                    400 -> Result.failure(Exception("Dữ liệu không hợp lệ"))
                    401 -> Result.failure(Exception("Chưa xác thực"))
                    409 -> Result.failure(Exception("Mục tiêu này đã tồn tại"))
                    500 -> Result.failure(Exception("Lỗi hệ thống"))
                    else -> Result.failure(Exception("Lỗi không xác định (${response.code()})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Hàm này sẽ làm mới cache từ API
    // Nó sẽ không trả về dữ liệu trực tiếp, mà sẽ cập nhật DataStore,
    // và Flow `goals` sẽ tự động phát ra dữ liệu mới.
    suspend fun refreshGoalsFromApi(): Result<Unit> {
        return dataMutex.withLock {
            try {
                val response = apiService.getLearningGoals()

                if (response.isSuccessful) {
                    val goalsList = response.body()?.results?.data
                    if (goalsList != null) {
                        // Lưu dữ liệu mới vào DataStore
                        goalDataStore.saveGoals(goalsList)
                        Result.success(Unit)
                    } else {
                        Result.failure(Exception("Không nhận được dữ liệu từ server"))
                    }
                } else {
                    when (response.code()) {
                        401 -> Result.failure(Exception("Chưa xác thực"))
                        500 -> Result.failure(Exception("Lỗi hệ thống"))
                        else -> Result.failure(Exception("Lỗi không xác định (${response.code()})"))
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // Lấy danh sách goal từ API
//    suspend fun fetchGoals(): Result<List<GoalSummary>> {
//        return try {
//            val response = apiService.getLearningGoals()
//
//            if (response.isSuccessful) {
//                val goalsList = response.body()?.results?.data
//                if (goalsList != null) {
//                    _goals.value = goalsList
//                    Result.success(goalsList)
//                } else {
//                    Result.failure(Exception("Không nhận được dữ liệu từ server"))
//                }
//            } else {
//                when (response.code()) {
//                    401 -> Result.failure(Exception("Chưa xác thực"))
//                    500 -> Result.failure(Exception("Lỗi hệ thống"))
//                    else -> Result.failure(Exception("Lỗi không xác định (${response.code()})"))
//                }
//            }
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }

    // Lấy chi tiết goal từ API
    suspend fun fetchGoalDetail(goalId: String): Result<Goal> {

        // Kiểm tra cache trước khi gọi API
        val cachedGoal = _goalDetails.value[goalId]
        if (cachedGoal != null) {
            Log.d("GoalRepository", "Found goal detail in cache for ID: $goalId")
            return Result.success(cachedGoal)
        }

        Log.d("GoalRepository", "Cache miss for goal ID: $goalId. Fetching from API.")
        return try {
            val response = apiService.getLearningGoalDetail(goalId)

            if (response.isSuccessful) {
                val goalDetail = response.body()?.results?.data
                if (goalDetail != null) {
                    // Cập nhật cache chi tiết goal
                    // tao 1 mutable map từ _goalDetails
                    val currentDetails = _goalDetails.value.toMutableMap()
                    // cập nhật hoặc thêm chi tiết goal mới
                    currentDetails[goalId] = goalDetail
                    // cập nhật stateFlow _goalDetails
                    _goalDetails.value = currentDetails

                    Result.success(goalDetail)
                } else {
                    Result.failure(Exception("Không nhận được dữ liệu từ server"))
                }
            } else {
                when (response.code()) {
                    401 -> Result.failure(Exception("Chưa xác thực"))
                    404 -> Result.failure(Exception("Mục tiêu không tồn tại"))
                    500 -> Result.failure(Exception("Lỗi hệ thống"))
                    else -> Result.failure(Exception("Lỗi không xác định (${response.code()})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        // Sử dụng Mutex để đảm bảo không có ai có thể refresh trong khi chúng ta đang xóa
        return dataMutex.withLock {
            val originalGoals = goals.first()
            val updatedGoals = originalGoals.toMutableList().apply { removeIf { it.id == goalId } }
            goalDataStore.saveGoals(updatedGoals)

            val currentDetails = _goalDetails.value.toMutableMap()
            if (currentDetails.containsKey(goalId)) {
                currentDetails.remove(goalId)
                _goalDetails.value = currentDetails
            }

            // Gọi API để xóa goal
            try {
                val response = apiService.deleteLearningGoal(goalId)
                if (response.isSuccessful && response.body()?.code == 200) {
                    Log.d("Goalrepo", "goiapithanhcong")
                    // Nếu API thành công, cache đã được cập nhật nên không cần làm gì thêm
                    Result.success(Unit)
                } else {
                    // 3. Nếu API thất bại, khôi phục lại cache về trạng thái ban đầu
                    Log.d("Goalrepo", "goiapikodc")
                    goalDataStore.saveGoals(originalGoals)
                    Result.failure(Exception("Xóa mục tiêu thất bại: ${response.message()}"))
                }
            } catch (e: Exception) {
                // 4. Nếu API thất bại do mạng, cũng khôi phục lại cache
                goalDataStore.saveGoals(originalGoals)
                Result.failure(e)
            }
        }
    }

    // Phương thức xóa cache, sẽ được gọi khi logout hoặc login
    suspend fun clearAllCache() {
        goalDataStore.clearCache()
        unitRepository.clearUnitCache()
        qnaRepository.clearQnACache()
        flashcardRepository.clearFlashcardCache()
        feedbackRepository.clearFeedbackCache()
        _goalDetails.value = emptyMap()
    }

    // Phương thức lấy goal từ cache local
    fun getCachedGoalDetail(goalId: String): Goal? {
        return _goalDetails.value[goalId]
    }

    /*
    Data Flow:
        Ui goi toi fetchGoals() cua ViewModel
        -> ViewModel goi toi fetchGoals() cua GoalRepository,
        -> Repository goi toi apiService.getLearningGoals() (@GET)
        -> API tra ve List<GoalSummary> trong response body
        Neu thanh cong:
        -> Repository cap nhat _goals.value,
        -> ViewModel nhan qua goals.collectAsState()
        -> UI tu dong render
        Neu that bai:
        -> Repository tra ve Result.failure
        -> ViewModel chuyen thanh UIState Error
        -> UI hien thi thong bao loi

    Co che cache:
        Khi can goal:
        ViewModel se kiem tra cache bang getCachedGoalDetail(goalId),
        Neu du lieu goalId da ton tai trong _goalDetails,
        tra ve goal tu _goalDetails cho ViewModel,

    State Flow:
        - _goals: danh sach tat ca cac goal hien co
          -> Luu danh sach GoalSummary
          -> Cap nhat khi goi fetchGoals()

        - _goalDetails: map chua chi tiet cua tung goal theo id StateFlow<Map<String, Goal>>
          -> Luu chi tiet Goal theo ID
          -> Cap nhat khi goi fetchGoalDetail()
        - Public Access:
          -> fetchGoals() cap nhat _goals
          -> fetchGoalDetail() cap nhat _goalDetails
          -> getCachedGoalDetail() tra ve chi tiet goal tu cache neu ton tai

    Tu dong cap nhat UI:
        - _goals va _goalDetails thay doi
        - UI se tu dong render lai khi stateFlow thay doi

    Xu ly loi:
        - Repository xu ly loi khi goi API -> result
        - ViewModel xu ly result va cap nhat stateFlow tương ứng
        - UI hien thi thong bao loi tu ViewModel

    Lifecycle:
        - StateFlow se tu huy khi Ui bi huy hoac ViewModel bi huy
     */

//    fun addGoal(goal: Goal) {
//        val currentGoals = _goals.value.toMutableList()
//        val existingIndex = currentGoals.indexOfFirst { it.id == goal.id }
//        if (existingIndex >= 0) {
//            currentGoals[existingIndex] = goal
//        } else {
//            currentGoals.add(goal)
//        }
//        _goals.value = currentGoals
//    }
//
//    fun deleteGoal(goalId: String) {
//        val currentGoals = _goals.value.toMutableList()
//        currentGoals.removeIf { it.id == goalId }
//        _goals.value = currentGoals
//    }
//
//    fun getGoal(goalId: String): Goal? {
//        return _goals.value.find { it.id == goalId }
//    }
}