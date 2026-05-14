package com.example.skillbuilder.ui.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.repository.ForgotPasswordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val forgotPasswordRepository: ForgotPasswordRepository
) : ViewModel() {

    private val _forgotPasswordState = MutableStateFlow<ForgotPasswordState>(ForgotPasswordState.Idle)
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState

    private val _validationErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val validationErrors: StateFlow<Map<String, String>> = _validationErrors

    fun sendResetLink(email: String) {
        // Reset validation errors
        _validationErrors.value = emptyMap()

        // Validate email
        val errors = mutableMapOf<String, String>()
        if (email.isEmpty()) {
            errors["email"] = "Vui lòng nhập email"
        } else if (!isValidEmail(email)) {
            errors["email"] = "Email không hợp lệ"
        }

        if (errors.isNotEmpty()) {
            _validationErrors.value = errors
            return
        }

        _forgotPasswordState.value = ForgotPasswordState.Loading

        viewModelScope.launch {
            val result = forgotPasswordRepository.forgotPassword(email)
            _forgotPasswordState.value = if (result.isSuccess) {
                ForgotPasswordState.Success(result.getOrNull() ?: "Email đặt lại mật khẩu đã được gửi")
            } else {
                ForgotPasswordState.Error(result.exceptionOrNull()?.message ?: "Đã xảy ra lỗi")
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
        return email.matches(emailRegex.toRegex())
    }

    fun resetState() {
        _forgotPasswordState.value = ForgotPasswordState.Idle
        _validationErrors.value = emptyMap()
    }
}

sealed class ForgotPasswordState {
    object Idle : ForgotPasswordState()
    object Loading : ForgotPasswordState()
    data class Success(val message: String) : ForgotPasswordState()
    data class Error(val message: String) : ForgotPasswordState()
}