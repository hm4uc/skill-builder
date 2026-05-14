package com.example.skillbuilder.ui.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.remote.dto.FeedbackItem
import com.example.skillbuilder.data.repository.FeedbackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FeedbackUiState(
    val feedbackContent: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val errorMessage: String? = null,
    val feedbackHistory: List<FeedbackItem> = emptyList()
)

@HiltViewModel
class FeedbackViewModel @Inject constructor(
    private val feedbackRepository: FeedbackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedbackUiState())
    val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()

    fun updateFeedbackContent(content: String) {
        _uiState.value = _uiState.value.copy(feedbackContent = content)
    }

    fun submitFeedback() {
        if (_uiState.value.feedbackContent.isBlank()) return

        _uiState.value = _uiState.value.copy(isSubmitting = true)

        viewModelScope.launch {
            val result = feedbackRepository.createFeedback(_uiState.value.feedbackContent)
            _uiState.value = _uiState.value.copy(
                isSubmitting = false,
                isSubmitted = result.isSuccess,
                errorMessage = if (result.isFailure) result.exceptionOrNull()?.message else null
            )

            if (result.isSuccess) {
                // Clear content after successful submission
                _uiState.value = _uiState.value.copy(feedbackContent = "")
                loadFeedbackHistory()
            }
        }
    }

    fun loadFeedbackHistory() {
        _uiState.value = _uiState.value.copy(isLoading = true)

        viewModelScope.launch {
            val result = feedbackRepository.getMyFeedback()
            val sortedList = result.getOrElse { emptyList() }
                .sortedByDescending { it.createdAt } // Sort by most recent first

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                feedbackHistory = sortedList,
                errorMessage = if (result.isFailure) result.exceptionOrNull()?.message else null
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
