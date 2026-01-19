package com.businesspro.platform.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun toFormattedDate(date: Date): String {
        return dateFormat.format(date)
    }

    fun toFormattedDateTime(date: Date): String {
        return dateTimeFormat.format(date)
    }

    fun toFormattedTime(date: Date): String {
        return timeFormat.format(date)
    }

    fun getCurrentDate(): String {
        return toFormattedDate(Date())
    }

    fun getCurrentDateTime(): String {
        return toFormattedDateTime(Date())
    }

    fun getCurrentTime(): String {
        return toFormattedTime(Date())
    }

    fun formatDuration(milliseconds: Long): String {
        val seconds = milliseconds / 1000
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val remainingSeconds = seconds % 60

        return when {
            hours > 0 -> String.format("%d:%02d:%02d", hours, minutes, remainingSeconds)
            minutes > 0 -> String.format("%d:%02d", minutes, remainingSeconds)
            else -> String.format("0:%02d", remainingSeconds)
        }
    }

    fun getRelativeTimeString(date: Date): String {
        val now = Date()
        val diff = now.time - date.time

        return when {
            diff < 60000 -> "только что"
            diff < 3600000 -> "${diff / 60000} мин назад"
            diff < 86400000 -> "${diff / 3600000} ч назад"
            diff < 604800000 -> "${diff / 86400000} дн назад"
            else -> toFormattedDate(date)
        }
    }

    fun parseDate(dateString: String): Date? {
        return try {
            dateFormat.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    fun parseDateTime(dateTimeString: String): Date? {
        return try {
            dateTimeFormat.parse(dateTimeString)
        } catch (e: Exception) {
            null
        }
    }

    fun isToday(date: Date): Boolean {
        val today = Date()
        return dateFormat.format(date) == dateFormat.format(today)
    }

    fun isYesterday(date: Date): Boolean {
        val yesterday = Date(System.currentTimeMillis() - 86400000)
        return dateFormat.format(date) == dateFormat.format(yesterday)
    }
}