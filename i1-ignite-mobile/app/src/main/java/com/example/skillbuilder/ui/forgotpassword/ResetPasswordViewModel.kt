package com.example.skillbuilder.ui.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.repository.ResetPasswordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val resetPasswordRepository: ResetPasswordRepository
) : ViewModel() {

    private val _resetPasswordState = MutableStateFlow<ResetPasswordState>(ResetPasswordState.Idle)
    val resetPasswordState: StateFlow<ResetPasswordState> = _resetPasswordState

    private val _validationErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val validationErrors: StateFlow<Map<String, String>> = _validationErrors

    fun resetPassword(email: String, newPassword: String, confirmPassword: String, otp: String) {
        // Reset validation errors
        _validationErrors.value = emptyMap()

        // Validate inputs
        val errors = mutableMapOf<String, String>()

        if (newPassword.isEmpty()) {
            errors["newPassword"] = "Vui lòng nhập mật khẩu mới"
        } else if (newPassword.length < 8) {
            errors["newPassword"] = "Mật khẩu phải có ít nhất 8 ký tự"
        }

        if (confirmPassword.isEmpty()) {
            errors["confirmPassword"] = "Vui lòng xác nhận mật khẩu"
        } else if (newPassword != confirmPassword) {
            errors["confirmPassword"] = "Mật khẩu xác nhận không khớp"
        }

        if (otp.isEmpty()) {
            errors["otp"] = "Vui lòng nhập mã OTP"
        } else if (otp.length != 6) {
            errors["otp"] = "Mã OTP không hợp lệ"
        }


        if (errors.isNotEmpty()) {
            _validationErrors.value = errors
            return
        }

        _resetPasswordState.value = ResetPasswordState.Loading

        viewModelScope.launch {
            val result = resetPasswordRepository.resetPassword(email, newPassword, confirmPassword, otp)
            _resetPasswordState.value = if (result.isSuccess) {
                ResetPasswordState.Success(result.getOrNull() ?: "Đặt lại mật khẩu thành công")
            } else {
                ResetPasswordState.Error(result.exceptionOrNull()?.message ?: "Đã xảy ra lỗi")
            }
        }
    }

    fun resetState() {
        _resetPasswordState.value = ResetPasswordState.Idle
        _validationErrors.value = emptyMap()
    }
}

sealed class ResetPasswordState {
    object Idle : ResetPasswordState()
    object Loading : ResetPasswordState()
    data class Success(val message: String) : ResetPasswordState()
    data class Error(val message: String) : ResetPasswordState()
}