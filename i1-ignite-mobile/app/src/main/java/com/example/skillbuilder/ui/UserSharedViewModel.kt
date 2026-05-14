package com.example.skillbuilder.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.emitAll

@HiltViewModel
class UserSharedViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

//    private val _userName = MutableStateFlow<String>("User")
//    val userName: StateFlow<String> = _userName
//
//    private val _isLoading = MutableStateFlow(false)
//    val isLoading: StateFlow<Boolean> = _isLoading

    // `userName` giờ đây là một StateFlow được biến đổi trực tiếp từ Flow của repository.
    // Nó sẽ tự động cập nhật mỗi khi dữ liệu profile trong cache thay đổi.
    val userName: StateFlow<String> = userProfileRepository.userProfile
        .map { userProfile ->
            // Nếu profile không null và tên không rỗng, thì lấy tên.
            // Ngược lại, trả về "User" làm giá trị mặc định.
            if (userProfile?.name?.isNotBlank() == true) {
                userProfile.name
            } else {
                "User"
            }
        }
        .stateIn(
            scope = viewModelScope,
            // Bắt đầu phát dữ liệu khi có người đăng ký (UI hiển thị)
            // và giữ kết nối trong 5 giây sau khi không còn ai đăng ký
            // để xử lý các thay đổi cấu hình (ví dụ: xoay màn hình) một cách mượt mà.
            started = SharingStarted.WhileSubscribed(5000),
            // Giá trị ban đầu trong khi chờ dữ liệu đầu tiên từ Flow.
            initialValue = "User"
        )

    init {
        // Khi ViewModel được tạo, ra lệnh cho repository làm mới dữ liệu từ API.
        // Việc này sẽ cập nhật cache, và Flow ở trên sẽ tự động nhận dữ liệu mới.
        refreshUserData()
    }

//    fun loadUserProfile() {
//        viewModelScope.launch {
//            _isLoading.value = true
//            try {
//                val result = userProfileRepository.fetchUserProfile()
//                result.fold(
//                    onSuccess = { profile ->
//                        _userName.value = profile.name ?: " "
//                    },
//                    onFailure = { /* giữ nguyên giá trị mặc định */ }
//                )
//            } catch (e: Exception) {
//                // Xử lý lỗi - giữ nguyên giá trị mặc định
//            } finally {
//                _isLoading.value = false
//            }
//        }
//    }

    fun refreshUserData() {
        viewModelScope.launch {
            userProfileRepository.refreshUserProfileFromApi()
        }
    }
}