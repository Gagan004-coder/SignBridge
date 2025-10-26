package com.accessicomm.app.di

import android.content.Context
import androidx.room.Room
import com.accessicomm.app.camera.CameraManager
import com.accessicomm.app.data.local.AccessiCommDatabase
import com.accessicomm.app.data.repository.AuthRepository
import com.accessicomm.app.data.repository.AuthRepositoryImpl
import com.accessicomm.app.data.repository.UserRepository
import com.accessicomm.app.data.repository.UserRepositoryImpl
import com.accessicomm.app.data.repository.MessagingRepository
import com.accessicomm.app.ml.hand_tracking.HandTracker
import com.accessicomm.app.ml.sign_language.SignLanguageDetector
import com.accessicomm.app.ml.object_detection.ObjectDetector
import com.accessicomm.app.ml.ocr.OCRProcessor
import com.accessicomm.app.ml.face_recognition.FaceRecognizer
import com.accessicomm.app.ml.scene_description.SceneDescriber
import com.accessicomm.app.service.SignLanguageService
import com.accessicomm.app.service.VisualAssistanceService
import com.accessicomm.app.service.VideoCallService
import com.accessicomm.app.service.HapticFeedbackService
import com.accessicomm.app.service.EmergencyService
import com.accessicomm.app.service.OfflineModeService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing app-wide dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .create()
    }

    @Provides
    @Singleton
    fun provideAccessiCommDatabase(
        @ApplicationContext context: Context
    ): AccessiCommDatabase {
        return Room.databaseBuilder(
            context,
            AccessiCommDatabase::class.java,
            "accessicomm_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        database: AccessiCommDatabase,
        gson: Gson
    ): UserRepository {
        return UserRepositoryImpl(database.userDao(), gson)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        database: AccessiCommDatabase,
        gson: Gson
    ): AuthRepository {
        return AuthRepositoryImpl(database.userDao(), gson)
    }

    // ✅ All classes with @Inject constructor are automatically provided by Hilt
    // No need for manual providers as Hilt handles the dependency graph
}