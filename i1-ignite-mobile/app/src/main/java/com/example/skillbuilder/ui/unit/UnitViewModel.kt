package com.example.skillbuilder.ui.unit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.repository.UnitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class UnitViewModel @Inject constructor(
    private val repository: UnitRepository
) : ViewModel() {

    private val _unitContent = MutableStateFlow("")
    val unitContent: StateFlow<String> = _unitContent.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadUnitContent(unitId: String) {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val response = repository.getUnitDetail(unitId)
                _unitContent.value = response
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Lỗi tải nội dung: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}