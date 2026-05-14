package com.example.skillbuilder.ui.qna

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.remote.dto.AnswerDetail
import com.example.skillbuilder.data.remote.dto.Question
import com.example.skillbuilder.data.remote.dto.SubmitAnswerRequest
import com.example.skillbuilder.data.remote.dto.SubmitAnswerResponse
import com.example.skillbuilder.data.remote.dto.UserAnswer
import com.example.skillbuilder.data.repository.QnARepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QnAViewModel @Inject constructor(
    private val repository: QnARepository
) : ViewModel() {

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    val questions: StateFlow<List<Question>> = _questions

    // Thêm map để lưu trữ answer IDs
    private val answerIdMap = mutableMapOf<String, List<Int>>()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _submissionResult = MutableStateFlow<SubmitAnswerResponse?>(null)
    val submissionResult: StateFlow<SubmitAnswerResponse?> = _submissionResult

    private val _answerDetails = MutableStateFlow<List<AnswerDetail>>(emptyList())
    val answerDetails: StateFlow<List<AnswerDetail>> = _answerDetails

    private val _showSkeleton = MutableStateFlow(true)
    val showSkeleton: StateFlow<Boolean> = _showSkeleton

    // Prevent double-fetch after generation
    private var hasGeneratedQuestions = false

    fun fetchQuestions(unitId: String, forceReload: Boolean = false) {
        // Only fetch if not generated in this session or forceReload is true
        if (hasGeneratedQuestions && !forceReload) return

        _isLoading.value = true
        _showSkeleton.value = true
        viewModelScope.launch {
            try {
                val response = repository.getQuestionsByUnit(unitId)
                val questionResponse = response.results.questions

                // Build answerIdMap and questions
                val newQuestions = mutableListOf<Question>()
                val newAnswerIdMap = mutableMapOf<String, List<Int>>()

                questionResponse.forEach { dto ->
                    val answerIds = dto.answers.map { it.id }
                    newAnswerIdMap[dto.id.toString()] = answerIds

                    newQuestions.add(
                        Question(
                            id = dto.id.toString(),
                            content = dto.content,
                            options = dto.answers.map { it.content },
                            correctAnswerIndex = dto.answers.indexOfFirst { it.isCorrect },
                            explanation = dto.answers.find { it.isCorrect }?.content ?: ""
                        )
                    )
                }

                answerIdMap.clear()
                answerIdMap.putAll(newAnswerIdMap)
                _questions.value = newQuestions

                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
                _showSkeleton.value = false
            }
        }
    }

    fun submitAnswers(unitId: String, answers: Map<String, Int>) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                // Chuyển đổi dữ liệu từ Map<String, Int> sang List<UserAnswer>
                val userAnswers = answers.map { (questionId, answerIndex) ->
                    val realAnswerId = answerIdMap[questionId]?.get(answerIndex) ?: -1
                    UserAnswer(
                            questionId = questionId.toInt(), // Chỉ chuyển sang Int khi gửi API
                            answerId = realAnswerId
                        )
                }

                val response = repository.submitAnswers(unitId, SubmitAnswerRequest(userAnswers))
                if (response.code == 200) {
                    _submissionResult.value = response
                    _answerDetails.value = response.results.details
                    _errorMessage.value = null
                } else {
                    _errorMessage.value = "Submission failed: ${response.message}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}