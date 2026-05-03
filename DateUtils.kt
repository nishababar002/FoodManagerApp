package com.example.foodmanagerapp.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {

    // Gets the days left as a formatted string for display
    fun getDaysLeft(expiryDateStr: String): String {
        val days = getDaysLeftAsLong(expiryDateStr)
        return when {
            days == null -> "Invalid Date"
            days < 0 -> "Expired"
            days == 0L -> "Expires today"
            days == 1L -> "1 day left"
            else -> "$days days left"
        }
    }

    // Gets the raw number of days left for sorting and filtering
    fun getDaysLeftAsLong(expiryDateStr: String): Long? {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        return try {
            val expiryDate = sdf.parse(expiryDateStr) ?: return null
            val currentDate = Date()

            // Compare dates without the time component
            val cal1 = Calendar.getInstance().apply { time = currentDate; clearTime() }
            val cal2 = Calendar.getInstance().apply { time = expiryDate; clearTime() }

            val diff = cal2.timeInMillis - cal1.timeInMillis
            TimeUnit.MILLISECONDS.toDays(diff)
        } catch (e: Exception) {
            null
        }
    }

    private fun Calendar.clearTime() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}
