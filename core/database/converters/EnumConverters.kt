package com.businesspro.platform.core.database.converters

import androidx.room.TypeConverter
import com.businesspro.platform.data.models.Company

class EnumConverters {
    @TypeConverter
    fun fromIndustryType(type: Company.IndustryType?): String? {
        return type?.name
    }

    @TypeConverter
    fun toIndustryType(name: String?): Company.IndustryType? {
        return name?.let { Company.IndustryType.valueOf(it) }
    }

    @TypeConverter
    fun fromStatus(status: Company.Status?): String? {
        return status?.name
    }

    @TypeConverter
    fun toStatus(name: String?): Company.Status? {
        return name?.let { Company.Status.valueOf(it) }
    }
}