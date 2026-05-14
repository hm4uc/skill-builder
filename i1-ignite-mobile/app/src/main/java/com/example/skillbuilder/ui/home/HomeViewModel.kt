package com.example.skillbuilder.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.model.LearningPlan
import com.example.skillbuilder.data.remote.dto.Goal
import com.example.skillbuilder.data.remote.dto.GoalSummary
import com.example.skillbuilder.data.repository.CalendarRepository
import com.example.skillbuilder.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import android.util.Log
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import java.time.LocalDateTime
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val goalRepository: GoalRepository,
    private val calendarRepository: CalendarRepository // Đã inject CalendarRepository
) : ViewModel() {

    // Định nghĩa khoảng thời gian làm mới.
    private val REFRESH_INTERVAL = 15.minutes.inWholeMilliseconds

    // State cho dữ liệu hiển thị trên Home
    private val _homeUiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val homeUiState: StateFlow<HomeUiState> = _homeUiState

    // State cho các khóa học gần đây sẽ được tạo từ Flow của repository
    val recentGoals: StateFlow<List<GoalSummary>> = goalRepository.goals
        .map { goals -> goals.sortedByDescending { it.createdAt }.take(5) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // State cho các hoạt động sắp tới
//    private val _upcomingPlans = MutableStateFlow<List<LearningPlan>>(emptyList())
//    val upcomingPlans: StateFlow<List<LearningPlan>> = _upcomingPlans
    // Lắng nghe trực tiếp Flow từ CalendarRepository
    val upcomingPlans: StateFlow<List<LearningPlan>> = calendarRepository.allScheduledUnits
        .map { plans ->
            val now = LocalDateTime.now()
            plans.filter { !it.isCompleted && it.startDateTime.isAfter(now) }
                .sortedBy { it.startDateTime }
                .take(5) // Lấy 5 lịch học sắp tới
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // State cho tiến độ tổng thể
    val overallProgress: StateFlow<Float> = goalRepository.goals
        .map { goals ->
            if (goals.isNotEmpty()) {
                goals.sumOf { it.processPercent }.toFloat() / goals.size / 100f
            } else {
                0f
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0f
        )


    // Thêm state cho thông báo xóa goal
    private val _deleteMessage = MutableStateFlow<String?>(null)
    val deleteMessage: StateFlow<String?> = _deleteMessage.asStateFlow()

    init {

        Log.d("HomeViewModel", "ViewModel initialized. Starting initial data load.")

        // Tải dữ liệu lần đầu tiên
        refreshData(showLoading = false) // Hiển thị skeleton loader lần đầu

        // Khởi tạo một coroutine để làm mới dữ liệu theo chu kỳ
        viewModelScope.launch {
            // Kiểm tra cache lần đầu tiên. Nếu rỗng, hiển thị loading.
            if (goalRepository.goals.first().isEmpty()) {
                _homeUiState.value = HomeUiState.Loading
                // Sau khi refresh xong, state sẽ tự chuyển thành Success hoặc Error
            } else {
                // Nếu cache đã có dữ liệu, hiển thị Success ngay lập tức.
                _homeUiState.value = HomeUiState.Success
            }
        }
        viewModelScope.launch {
            flow {
                while (true) {
                    delay(REFRESH_INTERVAL)
                    emit(Unit)
                }
            }.collect {
                Log.d("HomeViewModel", "Background refresh triggered by timer.")
                refreshData(showLoading = false)
            }
        }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun refreshData(showLoading: Boolean = false) {
        // Chỉ đặt trạng thái Loading nếu được yêu cầu (từ SwipeRefresh)
        // hoặc nếu state hiện tại đang không phải là Success
        // (tức là lần đầu load hoặc đang lỗi)
        if (showLoading || homeUiState.value !is HomeUiState.Loading) {
            _homeUiState.value = HomeUiState.Loading
        }
        Log.d("HomeViewModel", "Executing loadHomeData. showLoading = $showLoading")
        viewModelScope.launch {
            // Đồng thời làm mới goals và tải upcoming plans
            val goalRefreshResult = goalRepository.refreshGoalsFromApi()
            val calendarRefreshResult = calendarRepository.refreshScheduledUnitsFromApi()
//            _upcomingPlans.value = upcomingPlans

            if (goalRefreshResult.isSuccess && calendarRefreshResult.isSuccess) {
                _homeUiState.value = HomeUiState.Success
            } else {
                // Chỉ báo lỗi nếu không có dữ liệu thành công nào trước đó để hiển thị
                if (homeUiState.value !is HomeUiState.Loading) {
                    val errorMsg = goalRefreshResult.exceptionOrNull()?.message
                        ?: calendarRefreshResult.exceptionOrNull()?.message
                        ?: "Không thể tải dữ liệu"
                    _homeUiState.value = HomeUiState.Error(errorMsg)
                }
            }
            // Cập nhật UI state dựa trên kết quả làm mới
//            if (refreshResult.isSuccess) {
//                _homeUiState.value = HomeUiState.Success
//            } else {
//                // Chỉ hiển thị lỗi nếu đây là lần tải có skeleton
//                if (showLoading) {
//                    _homeUiState.value = HomeUiState.Error(
//                        refreshResult.exceptionOrNull()?.message ?: "Không thể tải dữ liệu"
//                    )
//                }
//            }
        }
    }

    // Hàm xóa goal
    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            val result = goalRepository.deleteGoal(goalId)
            result.fold(
                onSuccess = {
                    _deleteMessage.value = "Xóa mục tiêu thành công!"
                    // Không cần gọi lại loadHomeData vì UI sẽ tự cập nhật qua Flow
                    // Làm mới lịch vì có thể các buổi học của goal đã bị xóa
                    calendarRepository.refreshScheduledUnitsFromApi()
                },
                onFailure = {
                    _deleteMessage.value = "Lỗi: ${it.message}"
                }
            )
        }
    }

    // Hàm để xóa thông báo sau khi hiển thị
    fun clearDeleteMessage() {
        _deleteMessage.value = null
    }

//    fun refreshData() {
//        loadHomeData(showLoading = true)
//    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    object Success : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}