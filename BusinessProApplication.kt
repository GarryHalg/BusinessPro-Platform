package com.businesspro.platform

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.util.DebugLogger
import com.businesspro.platform.core.security.EncryptionManager
import com.google.android.material.color.DynamicColors
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class BusinessProApplication : Application(), ImageLoaderFactory {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var encryptionManager: EncryptionManager

    // ЗАМЕНА: Вместо реализации Configuration.Provider используем свойство
    val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(if (BuildConfig.DEBUG) android.util.Log.DEBUG else android.util.Log.ERROR)
            .build()

    override fun onCreate() {
        super.onCreate()

        // Инициализация приложения
        initTimber()
        initNotificationChannels()
        initDynamicColors()
        initEncryption()
    }

    private fun initTimber() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.d("Timber initialized in debug mode")
        } else {
            // В production можно использовать CrashlyticsTree
            // Timber.plant(CrashlyticsTree())
        }
    }

    private fun initNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Канал для синхронизации
            val syncChannel = NotificationChannel(
                "sync_channel",
                "Синхронизация данных",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Уведомления о синхронизации данных с облаком"
                setShowBadge(false)
            }

            // Канал для задач
            val taskChannel = NotificationChannel(
                "task_channel",
                "Задачи и уведомления",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о задачах, дедлайнах и действиях сотрудников"
                setShowBadge(true)
            }

            // Канал для аналитики
            val analyticsChannel = NotificationChannel(
                "analytics_channel",
                "Аналитика и отчеты",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Ежедневные/еженедельные отчеты и аналитика"
                setShowBadge(true)
            }

            notificationManager.createNotificationChannels(
                listOf(syncChannel, taskChannel, analyticsChannel)
            )
        }
    }

    private fun initDynamicColors() {
        // Применение Material You динамических цветов на поддерживаемых устройствах
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            DynamicColors.applyToActivitiesIfAvailable(this)
        }
    }

    private fun initEncryption() {
        // Инициализация ключей шифрования
        try {
            // Просто проверяем доступность encryptionManager
            Timber.d("Encryption manager available: ${encryptionManager::class.java.simpleName}")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize encryption manager")
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.1)
                    .build()
            }
            .respectCacheHeaders(false)
            .apply {
                if (BuildConfig.DEBUG) {
                    logger(DebugLogger())
                }
            }
            .build()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        // Очистка кэшей при нехватке памяти
        Timber.w("Low memory warning - clearing caches")

        val imageLoader = ImageLoader(this)
        imageLoader.memoryCache?.clear()
        imageLoader.diskCache?.clear()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // Оптимизация использования памяти
        when (level) {
            Application.TRIM_MEMORY_RUNNING_MODERATE,
            Application.TRIM_MEMORY_RUNNING_LOW,
            Application.TRIM_MEMORY_RUNNING_CRITICAL -> {
                Timber.d("Trimming memory - level: $level")
                // Можно освободить некоторые ресурсы
            }
        }
    }
}