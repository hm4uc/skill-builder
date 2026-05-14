package com.example.skillbuilder.data.remote

import android.content.Context
import com.example.skillbuilder.data.remote.api.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import com.chuckerteam.chucker.api.ChuckerInterceptor
import android.app.Application
import com.example.skillbuilder.data.local.preferences.UserPreferences
import com.example.skillbuilder.data.remote.interceptor.AuthInterceptor
import com.example.skillbuilder.data.remote.interceptor.TokenAuthenticator
import com.google.gson.Gson
import javax.inject.Provider
import com.example.skillbuilder.di.AuthEventBus


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://i1-ignite-backend.onrender.com/"

    /**
     * Cung cấp AuthInterceptor để thêm token vào header của các request
     * @param userPreferences Lưu trữ thông tin đăng nhập của người dùng
     */
    @Provides
    @Singleton
    fun provideAuthInterceptor(userPreferences: UserPreferences): AuthInterceptor {
        return AuthInterceptor(userPreferences)
    }

    /**
     * Cung cấp TokenAuthenticator để xử lý refresh token
     */
    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        userPreferences: UserPreferences,
        apiServiceProvider: Provider<ApiService>,
        authEventBus: AuthEventBus
    ): TokenAuthenticator {
        // Truyền AuthEventBus vào constructor
        return TokenAuthenticator(userPreferences, apiServiceProvider, authEventBus)
    }

    @Provides
    @Singleton
    fun provideHttpClient(
        context: Context,
        authInterceptor: AuthInterceptor, // Thêm AuthInterceptor để thêm token vào header
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(ChuckerInterceptor(context)) // Debug Response
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .addInterceptor(authInterceptor) // Thêm AuthInterceptor vào chuỗi interceptor
            .authenticator(tokenAuthenticator)
            // Thêm cấu hình timeout cần khi server cold start
            .connectTimeout(1200, TimeUnit.SECONDS) // Tăng thời gian kết nối
            .readTimeout(1200, TimeUnit.SECONDS)    // Tăng thời gian đọc
            .writeTimeout(1200, TimeUnit.SECONDS)   // Tăng thời gian ghi
            .build()
    }

    @Provides
    @Singleton
    fun provideContext(application: Application): Context {
        return application.applicationContext
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}