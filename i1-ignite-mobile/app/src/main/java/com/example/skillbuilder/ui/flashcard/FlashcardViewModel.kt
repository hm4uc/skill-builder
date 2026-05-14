package com.example.skillbuilder.ui.flashcard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillbuilder.data.remote.dto.Flashcard
import com.example.skillbuilder.data.repository.FlashcardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch


@HiltViewModel
class FlashcardViewModel @Inject constructor(
    private val repository: FlashcardRepository
) : ViewModel() {

    private val _flashcards = mutableStateListOf<Flashcard>()
    val flashcards: List<Flashcard> get() = _flashcards

    var isGenerating by mutableStateOf(false)
        private set

    private var _currentIndex by mutableIntStateOf(0)
    val currentIndex: Int get() = _currentIndex
    fun updateCurrentIndex(index: Int) {
        _currentIndex = index
    }

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: String? get() = _errorMessage.value
    fun setErrorMessage(message: String?) {
        _errorMessage.value = message
    }

    private val _successMessage = mutableStateOf<String?>(null)
    val successMessage: String? get() = _successMessage.value
    fun setSuccessMessage(message: String?) {
        _successMessage.value = message
    }

    private val _pendingDeleteFlashcard = mutableStateOf<Flashcard?>(null)
    val pendingDeleteFlashcard: Flashcard? get() = _pendingDeleteFlashcard.value
    fun setPendingDelete(flashcard: Flashcard?) {
        _pendingDeleteFlashcard.value = flashcard
    }

    var isLoading by mutableStateOf(false)
        private set

    var unitId by mutableStateOf("")
        private set

    fun loadFlashcards(unitId: String) {
        this.unitId = unitId

        viewModelScope.launch {
            isLoading = true
            try {
                _flashcards.clear()
                _flashcards.addAll(repository.getFlashcardsByUnit(unitId))
                if (_flashcards.isEmpty()) {
                    setErrorMessage("No flashcards found for this unit.")
                } else {
                    _currentIndex = 0 // Reset index when loading new flashcards
                }
            } catch (e: Exception) {
                setErrorMessage("Error: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun generateFlashcards() {
        viewModelScope.launch {
            isGenerating = true
            try {
                val generatedFlashcards = repository.generateFlashcardsForUnit(unitId)
                if (generatedFlashcards.isNotEmpty()) {
                    _flashcards.clear()
                    _flashcards.addAll(generatedFlashcards)
                    _currentIndex = 0
                    setSuccessMessage("Flashcards generated successfully!")
                } else {
                    setErrorMessage("No flashcards were generated")
                }
            } catch (e: Exception) {
                setErrorMessage("Error generating flashcards: ${e.message}")
            } finally {
                isGenerating = false
            }
        }
    }


    fun createFlashcard(front: String, back: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                val newFlashcard = repository.createFlashcard(unitId, front, back)
                _flashcards.add(newFlashcard)
                _currentIndex = _flashcards.size - 1 // Set index to the newly created flashcard
                setErrorMessage(null)
                setSuccessMessage("✨ Flashcard created successfully!")
            } catch (e: Exception) {
                setErrorMessage("Error creating flashcard: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun updateFlashcard(flashcardId: String, front: String, back: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                val updatedFlashcard = repository.updateFlashcard(flashcardId, unitId, front, back)
                val index = _flashcards.indexOfFirst { it.id == flashcardId }
                if (index != -1) {
                    _flashcards[index] = updatedFlashcard
                    _currentIndex = index // Update current index to the modified flashcard
                }
                setErrorMessage(null)
                setSuccessMessage("✓ Flashcard updated successfully!")
            } catch (e: Exception) {
                setErrorMessage("Error updating flashcard: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun deleteFlashcard(flashcardId: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                // Lấy index của flashcard sẽ xóa
                val indexToRemove = _flashcards.indexOfFirst { it.id == flashcardId }

                repository.deleteFlashcard(flashcardId, unitId)
                _flashcards.removeAll { it.id == flashcardId }

                // Điều chỉnh currentIndex sau khi xóa
                _currentIndex = when {
                    _flashcards.isEmpty() -> -1
                    indexToRemove >= _flashcards.size -> _flashcards.size - 1
                    else -> indexToRemove
                }
                setErrorMessage(null)
                setSuccessMessage("\uD83D\uDDD1\uFE0F Flashcard deleted successfully!")
            } catch (e: Exception) {
                setErrorMessage ("Error deleting flashcard: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun shuffleFlashcards() {
        viewModelScope.launch {
            try {
                _flashcards.shuffle()
                _currentIndex = 0 // Reset index after shuffling
                setErrorMessage(null)
            } catch (e: Exception) {
                setErrorMessage("Error shuffling flashcards: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

}
