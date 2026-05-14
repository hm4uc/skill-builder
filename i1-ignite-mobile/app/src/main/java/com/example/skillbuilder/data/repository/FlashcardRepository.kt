package com.example.skillbuilder.data.repository

import com.example.skillbuilder.data.local.datastore.FlashcardDataStore
import com.example.skillbuilder.data.local.datastore.ProfileDataStore
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.Flashcard
import com.example.skillbuilder.data.remote.dto.FlashcardCreateRequest
import com.example.skillbuilder.data.remote.dto.FlashcardUpdateRequest
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import retrofit2.Response

@Suppress("CAST_NEVER_SUCCEEDS")
class FlashcardRepository @Inject constructor(
    private val api: ApiService,
    private val flashcardDataStore: FlashcardDataStore,
) {
    suspend fun getFlashcardsByUnit(unitId: String): List<Flashcard> {

        // First try to get from cache
        val cachedFlashcards = flashcardDataStore.getFlashcards(unitId).first()
        if (cachedFlashcards != null && cachedFlashcards.isNotEmpty()) {
            return cachedFlashcards
        }

        return try {
            // First try to get existing flashcards
            val response = api.getFlashcardsByUnit(unitId)
            if (response.isSuccessful) {
                val flashcards = response.body()?.results?.flashcards ?: emptyList()

                // If no flashcards exist, generate them
                if (flashcards.isEmpty()) {
                    generateFlashcardsForUnit(unitId)
                } else {
                    val mappedFlashcards = flashcards.map { flashcard ->
                        Flashcard(
                            id = flashcard.id,
                            front = flashcard.front ?: "",
                            back = flashcard.back ?: "",
                            unitId = flashcard.unitId ?: unitId
                        )
                    }
                    // Save to cache
                    flashcardDataStore.saveFlashcards(unitId, mappedFlashcards)
                    mappedFlashcards
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            throw Exception("Error loading flashcards: ${e.message}")
        }
    }
    suspend fun generateFlashcardsForUnit(unitId: String): List<Flashcard> {
        return try {
            val response = api.generateFlashcardsForUnit(unitId)
            if (response.isSuccessful) {
                // Use the flashcards from the generation response
                val generatedFlashcards = response.body()?.results?.data?.map { generatedFlashcard ->
                    Flashcard(
                        id = generatedFlashcard.id,
                        front = generatedFlashcard.question,
                        back = generatedFlashcard.answer,
                        unitId = unitId // Use the provided unitId since it's not in the response
                    )
                } ?: emptyList()

                // Save to cache
                flashcardDataStore.saveFlashcards(unitId, generatedFlashcards)
                generatedFlashcards
            } else {
                throw Exception("Flashcard generation failed: ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            throw Exception("Error generating flashcards: ${e.message}")
        }
    }

    suspend fun createFlashcard(unitId: String, front: String, back: String): Flashcard {
        val request = FlashcardCreateRequest(unitId, front, back)
        val response = api.createFlashcard(request)
        // Xử lý response cho tạo mới
        if (response.isSuccessful) {
            val createResponse = response.body()
            createResponse?.results?.data?.let {
                val newFlashcard = Flashcard(
                    id = it.id,
                    front = it.question,
                    back = it.answer,
                    unitId = it.unit.unitId
                )

                // Update cache
                val currentFlashcards = flashcardDataStore.getFlashcards(unitId).first() ?: emptyList()
                val updatedFlashcards = currentFlashcards.toMutableList().apply { add(newFlashcard) }
                flashcardDataStore.saveFlashcards(unitId, updatedFlashcards)

                return newFlashcard
            } ?: throw Exception("Invalid create flashcard response")
        } else {
            throw Exception("Error creating flashcard: ${response.errorBody()?.string()}")
        }
    }

    suspend fun updateFlashcard(
        flashcardId: String,
        unitId: String,
        front: String,
        back: String
    ): Flashcard {
        val request = FlashcardUpdateRequest(unitId, front, back)
        val response = api.updateFlashcard(flashcardId, request)
        // Xử lý response cho cập nhật
        if (response.isSuccessful) {
            val updatedFlashcard = Flashcard(
                id = flashcardId,
                front = front,
                back = back,
                unitId = unitId
            )

            // Update cache
            val currentFlashcards = flashcardDataStore.getFlashcards(unitId).first() ?: emptyList()
            val updatedFlashcards = currentFlashcards.map {
                if (it.id == flashcardId) updatedFlashcard else it
            }
            flashcardDataStore.saveFlashcards(unitId, updatedFlashcards)

            return updatedFlashcard
        } else {
            throw Exception("Error updating flashcard: ${response.errorBody()?.string()}")
        }
    }

    suspend fun deleteFlashcard(flashcardId: String, unitId: String) {
        val response = api.deleteFlashcard(flashcardId)
        if (response.isSuccessful) {
            // Update cache
            val currentFlashcards = flashcardDataStore.getFlashcards(unitId).first() ?: emptyList()
            val updatedFlashcards = currentFlashcards.filter { it.id != flashcardId }
            flashcardDataStore.saveFlashcards(unitId, updatedFlashcards)
        } else {
            throw Exception("Error deleting flashcard: ${response.message()}")
        }
    }

    suspend fun clearFlashcardCache() {
        flashcardDataStore.clearFlashcardCache()
    }
}
