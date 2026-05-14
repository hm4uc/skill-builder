package com.example.skillbuilder.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.Goal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.skillbuilder.data.repository.GoalRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

// ViewModel for GoalInitiationScreen
@HiltViewModel
class GoalInitiationViewModel @Inject constructor(
    private val goalRepository: GoalRepository,
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
//    val isLoading: StateFlow<Boolean> = _isLoading
    val isLoading = _isLoading.asStateFlow()

    private val _errorMsg = MutableStateFlow<String?>(null)
//    val errorMsg: StateFlow<String?> = _errorMsg
    val errorMsg = _errorMsg.asStateFlow()


    // This will hold the full goal object with the generated plan (skills and units)
//    private val _createdGoal = MutableStateFlow<Goal?>(null)
//    val createdGoal: StateFlow<Goal?> = _createdGoal

    // Sử dụng SharedFlow cho sự kiện một lần (navigation)
    private val _goalCreationEvent = MutableSharedFlow<Goal>()
    val goalCreationEvent = _goalCreationEvent.asSharedFlow()

    fun generateLearningPlan(
        title: String,
        level: String?,
        estimateHours: Int,
        description: String?
    ) {
        _isLoading.value = true
        _errorMsg.value = null

        viewModelScope.launch {
            val result = goalRepository.generatePlan(title, level, estimateHours, description)
            result.fold(
                onSuccess = { goal ->
                    // The result is now a full Goal object with the generated plan
//                    _createdGoal.value = goal
                    // Phát một sự kiện duy nhất để điều hướng
                    _goalCreationEvent.emit(goal)
                },
                onFailure = { error ->
                    _errorMsg.value = error.message
                }
            )
            _isLoading.value = false
        }
    }

//    fun clearCreatedGoal() {
//        _createdGoal.value = null
//    }
}

sealed class GoalCreationUiState {
    object Initial : GoalCreationUiState()
    object Loading : GoalCreationUiState()
    data class Success(val goal: Goal) : GoalCreationUiState()
    data class Error(val message: String) : GoalCreationUiState()
}


