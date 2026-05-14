package com.example.skillbuilder.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.repository.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.skillbuilder.data.local.preferences.UserPreferences
import android.util.Patterns
import com.example.skillbuilder.di.AuthEventBus

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    internal val userPreferences: UserPreferences,
    // Inject AuthEventBus vào ViewModel
    internal val authEventBus: AuthEventBus
) : ViewModel() {
    // Trạng thái đăng nhập

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    // Lỗi validation
    private val _validationErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val validationErrors: StateFlow<Map<String, String>> = _validationErrors

    fun loginUser(email: String, password: String, rememberMe: Boolean = false) {
        // Reset lỗi trước đó
        _validationErrors.value = emptyMap()

        // Kiểm tra validation
        val errors = mutableMapOf<String, String>()
        if (email.isEmpty()) errors["email"] = "Email is required"
        if (password.isEmpty()) errors["password"] = "Password is required"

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
        _loginState.value = LoginState.Loading
        viewModelScope.launch {
            try {
                val result = loginRepository.loginUser(email, password, rememberMe)
                if (result.isSuccess) {
                    val loginData = result.getOrNull()
                    if (loginData != null) {
                        if (loginData.isNotNew) {
                            userPreferences.setOnboardingStatus(true)
                            _loginState.value = LoginState.LoginSuccessNavigateToHome
                        } else {
                            userPreferences.setOnboardingStatus(false)
                            _loginState.value = LoginState.LoginSuccessNavigateToOnboarding
                        }
                    } else {
                        _loginState.value = LoginState.Error("Login data is null")
                    }
                } else {
                    _loginState.value = LoginState.Error(
                        result.exceptionOrNull()?.message ?: "Login failed"
                    )
                }
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "Network error")
            }
        }
    }

    fun isUserLoggedIn(): Boolean {
        return loginRepository.isUserLoggedIn()
    }
    // Hàm để reset trạng thái đăng nhập
    fun logout() {
        viewModelScope.launch {
            loginRepository.logout()
            _loginState.value = LoginState.Idle
        }
    }

//    fun signOut() {
//        googleSignInClient.signOut()
//        loginRepository.logout()
//        _loginState.value = LoginState.Idle
//    }
}
// Trạng thái đăng nhập được cập nhật
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object LoginSuccessNavigateToHome : LoginState() // Trạng thái cho người dùng cũ
    object LoginSuccessNavigateToOnboarding : LoginState() // Trạng thái cho người dùng mới
    data class Error(val errorMessage: String) : LoginState()
}