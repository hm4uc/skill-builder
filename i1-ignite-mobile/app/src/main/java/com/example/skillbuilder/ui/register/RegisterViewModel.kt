package com.example.skillbuilder.ui.register

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.repository.RegisterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerRepository: RegisterRepository,
) : ViewModel() {
    // Trạng thái đăng ký
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    // Lỗi validation
    private val _validationErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val validationErrors: StateFlow<Map<String, String>> = _validationErrors

    fun registerUser(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        // Reset lỗi trước đó
        _validationErrors.value = emptyMap()

        // Kiểm tra validation
        val errors = mutableMapOf<String, String>()
        if (username.isEmpty()) errors["username"] = "Username is required"
        if (email.isEmpty()) errors["email"] = "Email is required"
        if (password.isEmpty()) errors["password"] = "Password is required"
        if (confirmPassword.isEmpty()) errors["confirmPassword"] = "Confirm password is required"
        if (password != confirmPassword) errors["confirmPassword"] = "Passwords do not match"
        if (password.length < 6) errors["password"] = "Password must be at least 6 characters"

        // Kiểm tra định dạng email
        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            errors["email"] = "Invalid email format"
        }


        // Nếu có lỗi, cập nhật state và không gọi API
        if (errors.isNotEmpty()) {
            _validationErrors.value = errors
            return
        }

        // Gọi API nếu validation thành công
        _registerState.value = RegisterState.Loading
        viewModelScope.launch {
            try {
                val result = registerRepository.registerUser(username, email, password)
                if (result.isSuccess) {
                    _registerState.value = RegisterState.Success
                } else {
                    _registerState.value = RegisterState.Error(
                        result.exceptionOrNull()?.message ?: "Registration failed"
                    )
                }
            } catch (e: Exception) {
                _registerState.value = RegisterState.Error(e.message ?: "Network error")
            }
        }
    }
    // Reset trạng thái đăng ký
    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}
// Trạng thái đăng ký
sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val errorMessage: String) : RegisterState()
}