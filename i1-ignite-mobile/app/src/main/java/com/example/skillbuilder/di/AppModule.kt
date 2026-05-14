@file:Suppress("DEPRECATION")

package com.example.skillbuilder.di

import com.example.skillbuilder.data.local.preferences.UserPreferences
import com.example.skillbuilder.data.repository.RegisterRepository
import com.example.skillbuilder.data.remote.api.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.example.skillbuilder.data.repository.HelloRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import com.example.skillbuilder.data.repository.ForgotPasswordRepository
import com.example.skillbuilder.data.repository.ResetPasswordRepository
import com.example.skillbuilder.data.local.datastore.GoalDataStore
import com.example.skillbuilder.data.local.datastore.CalendarDataStore
import com.example.skillbuilder.data.local.datastore.ProfileDataStore
import com.google.gson.Gson

//import com.google.android.gms.auth.api.signin.GoogleSignIn
//import com.google.android.gms.auth.api.signin.GoogleSignInClient
//import com.google.android.gms.auth.api.signin.GoogleSignInOptions

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideRegisterRepository(apiService: ApiService): RegisterRepository {
        return RegisterRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }

//    @Provides
//    @Singleton
//    fun provideGoogleSignInOptions(@ApplicationContext context: Context): GoogleSignInOptions {
//        val serverClientId = context.getString(R.string.google_web_client_id)
//        return GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//            .requestEmail()
//            .requestIdToken(serverClientId)
//            .build()
//    }
//
//    @Provides
//    @Singleton
//    fun provideGoogleSignInClient(
//        @ApplicationContext context: Context,
//        options: GoogleSignInOptions
//    ): GoogleSignInClient {
//        return GoogleSignIn.getClient(context, options)
//    }
    @Provides
    @Singleton
    fun provideForgotPasswordRepository(apiService: ApiService): ForgotPasswordRepository {
        return ForgotPasswordRepository(apiService)
    }
    //test
    @Provides
    @Singleton
    fun provideHelloRepository(apiService: ApiService): HelloRepository {
        return HelloRepository(apiService)
    }
    // Không cần hàm provide cho các Repository đã có @Inject constructor
    // Hilt sẽ tự biết cách tạo chúng, chỉ cần cung cấp các dependency mà chúng cần.
//    @Provides
//    @Singleton
//    fun provideGoalRepository(
//        apiService: ApiService,
//        goalDataStore: GoalDataStore
//    ): GoalRepository {
//        return GoalRepository(apiService, goalDataStore)
//    }

    @Provides
    @Singleton
    fun provideResetPasswordRepository(apiService: ApiService): ResetPasswordRepository {
        return ResetPasswordRepository(apiService)
    }

    // Cung cấp các DataStore
    @Provides
    @Singleton
    fun provideGoalDataStore(@ApplicationContext context: Context, gson: Gson): GoalDataStore {
        return GoalDataStore(context, gson)
    }

    @Provides
    @Singleton
    fun provideCalendarDataStore(@ApplicationContext context: Context): CalendarDataStore {
        return CalendarDataStore(context)
    }

    @Provides
    @Singleton
    fun provideProfileDataStore(@ApplicationContext context: Context, gson: Gson): ProfileDataStore {
        return ProfileDataStore(context, gson)
    }
}