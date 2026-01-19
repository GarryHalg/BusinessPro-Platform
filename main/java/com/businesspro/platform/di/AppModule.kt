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
import com.businesspro.platform.data.repository.TaskRepository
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
        return Room.databaseBuilder(context, AppDatabase::class.java, "businesspro.db")
            .fallbackToDestructiveMigration().build()
    }

    @Provides fun provideCompanyDao(db: AppDatabase) = db.companyDao()
    @Provides fun provideEmployeeDao(db: AppDatabase) = db.employeeDao()
    @Provides fun provideTaskDao(db: AppDatabase) = db.taskDao()
    @Provides fun provideCustomerDao(db: AppDatabase) = db.customerDao()
    @Provides fun provideWorkSessionDao(db: AppDatabase) = db.workSessionDao()
    @Provides fun provideKpiMetricDao(db: AppDatabase) = db.kpiMetricDao()
    @Provides fun provideAttachmentDao(db: AppDatabase) = db.attachmentDao()

    @Provides @Singleton
    fun provideGitHubApiManager(retrofit: Retrofit) = GitHubApiManager(retrofit)

    @Provides @Singleton
    fun provideMultiTenantGitHubManager(
        api: GitHubApiManager,
        enc: EncryptionManager
    ) = MultiTenantGitHubManager(api, enc)

    @Provides @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides @Singleton
    fun provideTaskRepository(dao: TaskDao) = TaskRepository(dao)

    @Provides @Singleton
    fun provideCustomerRepository(dao: CustomerDao) = CustomerRepository(dao)
}