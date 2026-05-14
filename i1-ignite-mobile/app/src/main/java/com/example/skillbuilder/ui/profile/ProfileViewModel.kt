package com.example.skillbuilder.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.remote.dto.UserProfile
import com.example.skillbuilder.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.skillbuilder.data.local.preferences.UserPreferences
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating

    private val _updateResult = MutableSharedFlow<UpdateResult>()
    val updateResult: SharedFlow<UpdateResult> = _updateResult

    init {
        // 1. Bắt đầu lắng nghe dữ liệu từ cache ngay lập tức.
        viewModelScope.launch {
            userProfileRepository.userProfile.collect { profile ->
                // Nếu có dữ liệu trong cache, cập nhật UI ngay.
                // Điều kiện `!is ProfileUiState.Loading` để tránh ghi đè lên trạng thái loading
                // khi người dùng chủ động kéo để làm mới.
                if (profile != null && uiState.value !is ProfileUiState.Loading) {
                    _uiState.value = ProfileUiState.Success(profile)
                }
            }
        }

        // 2. Kiểm tra trạng thái ban đầu của cache.
        viewModelScope.launch {
            val initialProfile = userProfileRepository.userProfile.first()
            if (initialProfile == null) {
                // Nếu cache rỗng, mới thực sự cần hiển thị loading và fetch dữ liệu.
                _uiState.value = ProfileUiState.Loading
                loadUserProfile(showLoading = false) // Không cần showLoading nữa vì đã set ở trên
            } else {
                // Nếu cache đã có dữ liệu, hiển thị nó và chỉ refresh nền.
                _uiState.value = ProfileUiState.Success(initialProfile)
                loadUserProfile(showLoading = false)
            }
        }
    }

    // Hàm dùng cho Swipe-to-refresh và Retry
    fun loadUserProfile(showLoading: Boolean = false) {
        if (showLoading && _uiState.value !is ProfileUiState.Loading) {
            _uiState.value = ProfileUiState.Loading
        }
        viewModelScope.launch {
            val result = userProfileRepository.refreshUserProfileFromApi()
            val cachedProfile = userProfileRepository.userProfile.first()

            // Sau khi refresh, cập nhật lại state một cách tường minh
            _uiState.value = when {
                // Ưu tiên hiển thị dữ liệu cache nếu có, kể cả khi refresh lỗi
                cachedProfile != null -> ProfileUiState.Success(cachedProfile)
                // Chỉ báo lỗi nếu không có gì trong cache để hiển thị
                else -> ProfileUiState.Error(result.exceptionOrNull()?.message ?: "Không thể tải thông tin")
            }
        }
    }

    fun markOnboardingAsSkipped() {
        viewModelScope.launch {
            userPreferences.setOnboardingStatus(true)
            // Phát tín hiệu thành công để trigger điều hướng
            _updateResult.emit(UpdateResult.Success("Onboarding skipped"))
        }
    }

//    fun loadUserProfile() {
//        _uiState.value = ProfileUiState.Loading
//
//        viewModelScope.launch {
//            try {
//                val result = userProfileRepository.fetchUserProfile()
//
//                result.fold(
//                    onSuccess = { profile ->
//                        _uiState.value = ProfileUiState.Success(profile)
//                    },
//                    onFailure = { error ->
//                        _uiState.value = ProfileUiState.Error(error.message ?: "Không thể tải thông tin người dùng")
//                    }
//                )
//            } catch (e: Exception) {
//                _uiState.value = ProfileUiState.Error(e.message ?: "Đã xảy ra lỗi")
//            }
//        }
//    }

    fun updateUserProfile(
        fullName: String,
        age: Int,
        job: String,
        field: String,
        freeTime: Int
    ) {
        _isUpdating.value = true
        viewModelScope.launch {
            try {
                val result = userProfileRepository.updateUserProfile(
                    fullName, age, job, field, freeTime
                )

                result.fold(
                    onSuccess = {
                        userPreferences.setOnboardingStatus(true)
                        _updateResult.emit(UpdateResult.Success("Cập nhật thông tin thành công"))
//                        loadUserProfile() // Tải lại thông tin sau khi cập nhật
                    },
                    onFailure = { error ->
                        _updateResult.emit(UpdateResult.Error(error.message ?: "Cập nhật thông tin thất bại"))
                    }
                )
            } catch (e: Exception) {
                _updateResult.emit(UpdateResult.Error(e.message ?: "Đã xảy ra lỗi"))
            } finally {
                _isUpdating.value = false
            }
        }
    }
}

// Các trạng thái UI
sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(val profile: UserProfile) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

sealed class UpdateResult {
    data class Success(val message: String) : UpdateResult()
    data class Error(val message: String) : UpdateResult()
}