package com.example.skillbuilder.ui.login

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.model.User
import com.example.skillbuilder.data.repository.GoogleAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class GoogleAuthViewModel @Inject constructor(
    private val repository: GoogleAuthRepository
) : ViewModel() {

    var user by mutableStateOf<User?>(null)
    var isLoading by mutableStateOf(false)

    suspend fun getGoogleAuthUrl(): Pair<String, String> {
        isLoading = true
        return try {
            val (url, verifier) = repository.getAuthUrl()
            Log.d("GoogleAuthViewModel", "Received URL: $url")
            Pair(url, verifier)
        } catch (e: Exception) {
            isLoading = false
            throw e
        }
    }

    fun handleGoogleRedirectCode(
        code: String,
        codeVerifier: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                isLoading = true
                user = repository.loginWithCode(code, codeVerifier)
                onSuccess()
            } catch (e: Exception) {
                val errorMsg = when {
                    e.message?.contains("500") == true -> "Server error, please try again later"
                    e.message?.contains(
                        "network",
                        ignoreCase = true
                    ) == true -> "Network error, check your connection"

                    else -> e.message ?: "Unknown error occurred"
                }
                onError(errorMsg)
            } finally {
                isLoading = false
            }
        }
    }
}