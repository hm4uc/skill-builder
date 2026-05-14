package com.example.skillbuilder.ui.settings

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.repository.CalendarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val calendarRepository: CalendarRepository
) : ViewModel() {

    @RequiresApi(Build.VERSION_CODES.O)
    fun enableNotifications() {
        viewModelScope.launch {
            calendarRepository.rescheduleAllFutureNotifications()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun disableNotifications() {
        viewModelScope.launch {
            calendarRepository.cancelAllNotifications()
        }
    }
}