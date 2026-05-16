package com.skybridge.gcs.di

import android.content.Context
import androidx.room.Room
import com.skybridge.gcs.auth.AuthRepository
import com.skybridge.gcs.auth.TokenManager
import com.skybridge.gcs.data.db.AppDatabase
import com.skybridge.gcs.data.db.DroneDao
import com.skybridge.gcs.data.db.FlightLogDao
import com.skybridge.gcs.data.remote.SkyBridgeApiService
import com.skybridge.gcs.security.InputSanitizer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val token = tokenManager.getAccessToken()
                val request = if (token != null && !token.startsWith("offline")) {
                    chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer $token")
                        .build()
                } else {
                    chain.request()
                }
                chain.proceed(request)
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.skybridge.io/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideSkyBridgeApiService(retrofit: Retrofit): SkyBridgeApiService {
        return retrofit.create(SkyBridgeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "skybridge.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideDroneDao(db: AppDatabase): DroneDao = db.droneDao()

    @Provides
    @Singleton
    fun provideFlightLogDao(db: AppDatabase): FlightLogDao = db.flightLogDao()

    @Provides
    @Singleton
    fun provideInputSanitizer(): InputSanitizer = InputSanitizer()

    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext context: Context): TokenManager = TokenManager(context)

    @Provides
    @Singleton
    fun provideAuthRepository(
        api: SkyBridgeApiService,
        tokenManager: TokenManager,
        inputSanitizer: InputSanitizer
    ): AuthRepository = AuthRepository(api, tokenManager, inputSanitizer)
}