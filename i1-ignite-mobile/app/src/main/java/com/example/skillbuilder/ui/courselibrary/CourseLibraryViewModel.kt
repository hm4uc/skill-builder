package com.example.skillbuilder.ui.courselibrary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.remote.dto.Goal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.skillbuilder.data.repository.GoalRepository
import com.example.skillbuilder.data.remote.dto.GoalSummary
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first

@HiltViewModel
class CourseLibraryViewModel @Inject constructor(
    private val goalRepository: GoalRepository
) : ViewModel() {

    // Trạng thái UI
    private val _uiState = MutableStateFlow<LibraryUiState>(LibraryUiState.Loading)
    val uiState: StateFlow<LibraryUiState> = _uiState

    // State cho goal được chọn
    private val _selectedGoal = MutableStateFlow<Goal?>(null)
    val selectedGoal: StateFlow<Goal?> = _selectedGoal

    // State cho chi tiết goal
    private val _goalDetailState = MutableStateFlow<GoalDetailState>(GoalDetailState.Loading)
    val goalDetailState: StateFlow<GoalDetailState> = _goalDetailState

    // State cho thông báo xóa
    private val _deleteMessage = MutableStateFlow<String?>(null)
    val deleteMessage: StateFlow<String?> = _deleteMessage.asStateFlow()

    // State cho chức năng "Tạo lại"
    private val _regenerationState = MutableStateFlow<RegenerationState>(RegenerationState.Idle)
    val regenerationState: StateFlow<RegenerationState> = _regenerationState.asStateFlow()

    // Khởi tạo ViewModel
    init {
        viewModelScope.launch {
            goalRepository.goals.collect { goals ->
                if (uiState.value !is LibraryUiState.Loading) {
                    _uiState.value = if (goals.isEmpty()) LibraryUiState.Empty else LibraryUiState.Success(goals)
                }
            }
        }

        viewModelScope.launch {
            val initialGoals = goalRepository.goals.first()
            if (initialGoals.isEmpty()) {
                _uiState.value = LibraryUiState.Loading
                refreshData(showLoading = false)
            } else {
                _uiState.value = LibraryUiState.Success(initialGoals)
                refreshData(showLoading = false)
            }
        }
    }
    // Hàm làm mới dữ liệu với tùy chọn hiển thị loading
    fun refreshData(showLoading: Boolean = false) {
        // Chỉ đặt trạng thái loading nếu được yêu cầu và hiện không ở trạng thái loading
        if (showLoading && _uiState.value !is LibraryUiState.Loading) {
            _uiState.value = LibraryUiState.Loading
        }
        viewModelScope.launch {
            val result = goalRepository.refreshGoalsFromApi()
            // Nếu refresh lỗi và đang ở trạng thái loading, thì hiển thị lỗi
            val currentGoals = goalRepository.goals.first()
            _uiState.value = when {
                result.isSuccess -> {
                    if (currentGoals.isEmpty()) LibraryUiState.Empty else LibraryUiState.Success(currentGoals)
                }
                else -> { // result.isFailure
                    // Chỉ hiển thị lỗi nếu không có dữ liệu cache để hiển thị
                    if (currentGoals.isEmpty()) {
                        LibraryUiState.Error(result.exceptionOrNull()?.message ?: "Không thể tải dữ liệu")
                    } else {
                        // Nếu có cache, vẫn hiển thị cache và có thể gửi một thông báo lỗi nhỏ (ví dụ: Snackbar)
                        LibraryUiState.Success(currentGoals)
                    }
                }
            }
        }
    }
    // Hàm này giờ chỉ cần gọi refresh từ repository
    private fun loadGoals() {
        viewModelScope.launch {
            goalRepository.refreshGoalsFromApi().onFailure { error ->
                // Nếu làm mới thất bại, uiState sẽ tự động bắt lỗi và cập nhật
                // nhưng chúng ta có thể log lỗi ở đây nếu cần
            }
        }
    }

    // Tải chi tiết của goal từ API
    fun loadGoalDetail(goalId: String) {
        viewModelScope.launch {
            _goalDetailState.value = GoalDetailState.Loading
            val cachedGoal = goalRepository.getCachedGoalDetail(goalId)
            if (cachedGoal != null) {
                _goalDetailState.value = GoalDetailState.Success(cachedGoal)
                goalRepository.fetchGoalDetail(goalId) // Vẫn fetch nền để cập nhật
                return@launch
            }
            val result = goalRepository.fetchGoalDetail(goalId)
            result.fold(
                onSuccess = { goal -> _goalDetailState.value = GoalDetailState.Success(goal) },
                onFailure = { error -> _goalDetailState.value = GoalDetailState.Error(error.message ?: "Lỗi") }
            )
        }
    }

    // Hàm xóa goal
    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            val result = goalRepository.deleteGoal(goalId)
            result.fold(
                onSuccess = {
                    _deleteMessage.value = "Xóa mục tiêu thành công"
                    // UI sẽ tự cập nhật vì nó đang lắng nghe Flow từ repository
                },
                onFailure = { error ->
                    _deleteMessage.value = "Lỗi: ${error.message}"
                }
            )
        }
    }

    // Hàm mới để xóa goal và điều hướng về màn hình tạo lại
    fun deleteAndRegenerateGoal(goalId: String) {
        viewModelScope.launch {
            _regenerationState.value = RegenerationState.Loading
            val result = goalRepository.deleteGoal(goalId)
            result.fold(
                onSuccess = {
                    _regenerationState.value = RegenerationState.Success
                },
                onFailure = { error ->
                    _regenerationState.value = RegenerationState.Error(error.message ?: "Xóa thất bại")
                }
            )
        }
    }

    // Hàm để reset trạng thái "Tạo lại" về ban đầu
    fun resetRegenerationState() {
        _regenerationState.value = RegenerationState.Idle
    }

    // Hàm để xóa thông báo xac nhan xóa
    fun clearDeleteMessage() {
        _deleteMessage.value = null
    }

    // Làm mới dữ liệu
//    fun refreshData() {
//        loadGoals()
//    }
}

// Sealed class biểu thị các trạng thái UI khác nhau
sealed class LibraryUiState {
    object Loading : LibraryUiState()
    object Empty : LibraryUiState()
    data class Success(val goals: List<GoalSummary>) : LibraryUiState()
    data class Error(val message: String) : LibraryUiState()
}
sealed class GoalDetailState {
    object Loading : GoalDetailState()
    data class Success(val goal: Goal) : GoalDetailState()
    data class Error(val message: String) : GoalDetailState()
}
sealed class RegenerationState {
    object Idle : RegenerationState() // Trạng thái ban đầu
    object Loading : RegenerationState() // Đang xóa
    object Success : RegenerationState() // Xóa thành công
    data class Error(val message: String) : RegenerationState() // Có lỗi
}


/*
Data Flow cho CourseLibraryViewModel:
    1. LoadGoals() (ViewModel)
    -> khoi tao UI -> (init) loadGoals() -> fetchGoals() (GoalRepository) -> API call
    -> nhận danh sách GoalSummary

    Neu thanh cong: (repository trả về Result.success)
    -> cập nhật _uiState.value = LibraryUiState.Success (hoac empty nếu không có mục tiêu)
    Neu that bai: (repository trả về Result.failure)
    -> cập nhật _uiState.value = LibraryUiState.Error

    -> Cap nhat UI theo _uiState
    2. LoadGoalDetail(goalId: String) (ViewModel) (chua dung den)
    -> su dung co che cache
    -> kiểm tra cache trước (getCachedGoalDetail)
    -> nếu có, cập nhật _selectedGoal.value
    -> nếu không, gọi fetchGoalDetail() (GoalRepository) -> API call
*/