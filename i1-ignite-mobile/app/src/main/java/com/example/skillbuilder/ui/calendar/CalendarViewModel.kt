package com.example.skillbuilder.ui.calendar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.model.LearningPlan
import com.example.skillbuilder.data.repository.CalendarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.emitAll

// Sealed class biểu thị các trạng thái UI khác nhau
sealed class CalendarUiState {
    object Loading : CalendarUiState()
    data class Success(val plansByDate: Map<LocalDate, List<LearningPlan>>,
                       val isEmpty: Boolean) : CalendarUiState()
    data class Error(val message: String) : CalendarUiState()
}

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val calendarRepository: CalendarRepository
) : ViewModel() {

//    private val _uiState = MutableStateFlow<CalendarUiState>(CalendarUiState.Loading)
//    val uiState: StateFlow<CalendarUiState> = _uiState

    val uiState: StateFlow<CalendarUiState> = calendarRepository.allScheduledUnits
        .map<List<LearningPlan>, CalendarUiState> { plans ->
            val plansByDate = plans.groupBy { it.startDateTime.toLocalDate() }
            CalendarUiState.Success(plansByDate, plans.isEmpty())
        }
        .catch { error -> emit(CalendarUiState.Error(error.message ?: "An unknown error occurred")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CalendarUiState.Loading
        )

    // Thêm lại State cho ngày được chọn từ ViewModel cũ
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate

    init {
        refreshData()
    }

//    fun loadAllPlans() {
//        viewModelScope.launch {
//            _uiState.value = CalendarUiState.Loading
//            val result = calendarRepository.getAllScheduledUnits()
//            result.fold(
//                onSuccess = { plans ->
//                    // Nhóm các buổi học theo ngày để hiển thị trên lịch
//                    val plansByDate = plans.groupBy { it.startDateTime.toLocalDate() }
//                    _uiState.value = CalendarUiState.Success(plansByDate, plans.isEmpty())
//                },
//                onFailure = { error ->
//                    _uiState.value = CalendarUiState.Error(error.message ?: "An unknown error occurred")
//                }
//            )
//        }
//    }

    // Thêm lại hàm cập nhật ngày được chọn
    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    // Hàm refresh dữ liệu
    fun refreshData() {
        viewModelScope.launch {
            calendarRepository.refreshScheduledUnitsFromApi()
        }
    }
}