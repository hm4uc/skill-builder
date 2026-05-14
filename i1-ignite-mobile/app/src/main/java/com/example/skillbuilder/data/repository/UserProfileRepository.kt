package com.example.skillbuilder.data.repository

import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.UpdateProfileRequest
import com.example.skillbuilder.data.remote.dto.UpdatedProfile
import com.example.skillbuilder.data.remote.dto.UserProfile
import javax.inject.Inject
import javax.inject.Singleton
import com.example.skillbuilder.data.local.datastore.ProfileDataStore
import kotlinx.coroutines.flow.Flow
@Singleton
class UserProfileRepository @Inject constructor(
    private val apiService: ApiService,
    private val profileDataStore: ProfileDataStore
) {
    val userProfile: Flow<UserProfile?> = profileDataStore.cachedUserProfile

    suspend fun refreshUserProfileFromApi(): Result<Unit> {
        return try {
            val response = apiService.getUserProfile()
            if (response.isSuccessful) {
                val profile = response.body()?.results
                if (profile != null) {
                    profileDataStore.saveUserProfile(profile)
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Không nhận được dữ liệu profile từ server"))
                }
            } else {
                Result.failure(Exception("Lỗi API: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
//    suspend fun fetchUserProfile(): Result<UserProfile> {
//        return try {
//            val response = apiService.getUserProfile()
//
//            if (response.isSuccessful) {
//                val profile = response.body()?.results
//                if (profile != null) {
//                    _userProfile.value = profile
//                    Result.success(profile)
//                } else {
//                    Result.failure(Exception("Không nhận được dữ liệu từ server"))
//                }
//            } else {
//                when (response.code()) {
//                    401 -> Result.failure(Exception("Chưa xác thực"))
//                    500 -> Result.failure(Exception("Lỗi hệ thống"))
//                    else -> Result.failure(Exception("Lỗi không xác định (${response.code()})"))
//                }
//            }
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }

    suspend fun updateUserProfile(
        fullName: String,
        age: Int,
        job: String,
        field: String,
        freeTime: Int
    ): Result<UpdatedProfile> {
        return try {
            val request = UpdateProfileRequest(fullName, age, job, field, freeTime)
            val response = apiService.updateUserProfile(request)

            if (response.isSuccessful) {
                val updatedProfile = response.body()?.results
                if (updatedProfile != null) {
                    // Sau khi cập nhật thành công, cần fetch lại profile để cập nhật cache
                    refreshUserProfileFromApi()
                    Result.success(updatedProfile)
                } else {
                    Result.failure(Exception("Không nhận được dữ liệu từ server"))
                }
            } else {
                when (response.code()) {
                    400 -> Result.failure(Exception("Dữ liệu không hợp lệ"))
                    401 -> Result.failure(Exception("Chưa xác thực"))
                    500 -> Result.failure(Exception("Lỗi hệ thống"))
                    else -> Result.failure(Exception("Lỗi không xác định (${response.code()})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun clearCache() {
        profileDataStore.clearCache()
    }
}