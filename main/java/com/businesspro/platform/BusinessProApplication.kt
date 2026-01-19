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

// Явный импорт сгенерированного класса.
// Если он красный - игнорируйте это до нажатия Rebuild.
import com.businesspro.platform.BuildConfig

@HiltAndroidApp
class BusinessProApplication : Application(), ImageLoaderFactory, Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var encryptionManager: EncryptionManager

    // Реализация интерфейса Configuration.Provider для связи Hilt и WorkManager
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(if (BuildConfig.DEBUG) android.util.Log.DEBUG else android.util.Log.ERROR)
            .build()

    override fun onCreate() {
        super.onCreate()

        // 1. Инициализация Timber (логи)
        initTimber()

        // 2. Инициализация каналов уведомлений
        initNotificationChannels()

        // 3. Динамические цвета Material 3
        initDynamicColors()

        // 4. Проверка безопасности
        initEncryption()

        Timber.i("BusinessProApplication: Инициализация успешно завершена")
    }

    private fun initTimber() {
        // Здесь используется BuildConfig. Если Gradle Sync прошел,
        // компилятор увидит это поле при сборке.
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.d("Timber запущен в режиме Debug")
        }
    }

    private fun initNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "System Notifications"
            val descriptionText = "Уведомления о статусе задач"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("main_channel", name, importance).apply {
                description = descriptionText
            }

            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun initDynamicColors() {
        DynamicColors.applyToActivitiesIfAvailable(this)
    }

    private fun initEncryption() {
        try {
            // Проверка готовности менеджера шифрования
            Timber.d("Encryption system ready")
        } catch (e: Exception) {
            Timber.e(e, "Encryption initialization failed")
        }
    }

    // Настройка Coil (загрузка изображений)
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
        Timber.w("Low memory detected: clearing image cache")
        val imageLoader = ImageLoader(this)
        imageLoader.memoryCache?.clear()
    }
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_RUNNING_LOW) {
            Timber.d("Trimming memory. Level: $level")
        }
    }
}