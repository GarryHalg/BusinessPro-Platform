package com.businesspro.platform.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.businesspro.platform.core.database.converters.*
import com.businesspro.platform.core.database.dao.*
import com.businesspro.platform.core.database.entities.*

@Database(
    entities = [
        CompanyEntity::class,
        EmployeeEntity::class,
        TaskEntity::class,
        WorkSessionEntity::class,
        KpiMetricEntity::class,
        AttachmentEntity::class,
        CustomerEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    DateConverter::class,
    UUIDConverter::class,
    StringListConverter::class,
    EnumConverters::class
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun companyDao(): CompanyDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun taskDao(): TaskDao
    abstract fun workSessionDao(): WorkSessionDao
    abstract fun kpiMetricDao(): KpiMetricDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun customerDao(): CustomerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "businesspro.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}