package com.example.skillbuilder.di

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton


sealed class AuthEvent {
    // Sự kiện cho biết session đã hết hạn (refresh token thất bại).
    object SessionExpired : AuthEvent()
}

@Singleton
class AuthEventBus @Inject constructor() {
    // MutableSharedFlow là nơi chúng ta sẽ "gửi" sự kiện vào.
    // extraBufferCapacity=1 đảm bảo sự kiện gần nhất sẽ được giữ lại cho subscriber mới.
    private val _events = MutableSharedFlow<AuthEvent>(extraBufferCapacity = 1)

    // UI sẽ lắng nghe từ SharedFlow này, đây là một flow chỉ đọc (read-only).
    val events = _events.asSharedFlow()

    // Hàm để gửi sự kiện mới vào bus.
    suspend fun postEvent(event: AuthEvent) {
        _events.emit(event)
    }
}