package com.businesspro.platform.di

import android.content.Context
import androidx.room.Room
import com.businesspro.platform.core.database.AppDatabase
import com.businesspro.platform.core.database.dao.*
import com.businesspro.platform.core.networking.GitHubApiManager
import com.businesspro.platform.core.networking.MultiTenantGitHubManager
import com.businesspro.platform.core.security.EncryptionManager
import com.businesspro.platform.data.local.DataStoreManager
import com.businesspro.platform.data.repositories.*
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "businesspro.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideCompanyDao(database: AppDatabase): CompanyDao {
        return database.companyDao()
    }

    @Provides
    @Singleton
    fun provideEmployeeDao(database: AppDatabase): EmployeeDao {
        return database.employeeDao()
    }

    @Provides
    @Singleton
    fun provideTaskDao(database: AppDatabase): TaskDao {
        return database.taskDao()
    }

    @Provides
    @Singleton
    fun provideWorkSessionDao(database: AppDatabase): WorkSessionDao {
        return database.workSessionDao()
    }

    @Provides
    @Singleton
    fun provideKpiMetricDao(database: AppDatabase): KpiMetricDao {
        return database.kpiMetricDao()
    }

    @Provides
    @Singleton
    fun provideAttachmentDao(database: AppDatabase): AttachmentDao {
        return database.attachmentDao()
    }

    @Provides
    @Singleton
    fun provideCustomerDao(database: AppDatabase): CustomerDao {
        return database.customerDao()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("Accept", "application/vnd.github.v3+json")
                    .addHeader("User-Agent", "BusinessPro-Platform")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideGitHubApiManager(retrofit: Retrofit): GitHubApiManager {
        return GitHubApiManager(retrofit)
    }

    @Provides
    @Singleton
    fun provideMultiTenantGitHubManager(
        gitHubApiManager: GitHubApiManager,
        encryptionManager: EncryptionManager
    ): MultiTenantGitHubManager {
        return MultiTenantGitHubManager(gitHubApiManager, encryptionManager)
    }

    @Provides
    @Singleton
    fun provideEncryptionManager(@ApplicationContext context: Context): EncryptionManager {
        return EncryptionManager(context)
    }

    @Provides
    @Singleton
    fun provideDataStoreManager(@ApplicationContext context: Context): DataStoreManager {
        return DataStoreManager(context)
    }

    @Provides
    @Singleton
    fun provideCompanyRepository(
        companyDao: CompanyDao,
        multiTenantGitHubManager: MultiTenantGitHubManager
    ): CompanyRepository {
        return CompanyRepository(companyDao, multiTenantGitHubManager)
    }

    @Provides
    @Singleton
    fun provideEmployeeRepository(
        employeeDao: EmployeeDao
    ): EmployeeRepository {
        return EmployeeRepository(employeeDao)
    }

    @Provides
    @Singleton
    fun provideTaskRepository(
        taskDao: TaskDao
    ): TaskRepository {
        return TaskRepository(taskDao)
    }

    @Provides
    @Singleton
    fun provideWorkSessionRepository(
        workSessionDao: WorkSessionDao
    ): WorkSessionRepository {
        return WorkSessionRepository(workSessionDao)
    }

    @Provides
    @Singleton
    fun provideAnalyticsRepository(
        companyDao: CompanyDao,
        workSessionDao: WorkSessionDao,
        taskDao: TaskDao
    ): AnalyticsRepository {
        return AnalyticsRepository(companyDao, workSessionDao, taskDao)
    }
}