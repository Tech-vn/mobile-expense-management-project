package com.example.chitieu.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val locale = Locale.Builder().setLanguage("vi").setRegion("VN").build()

    fun formatDate(millis: Long, pattern: String = "dd/MM/yyyy"): String {
        val sdf = SimpleDateFormat(pattern, locale)
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm - dd/MM/yyyy", locale)
        return sdf.format(Date(millis))
    }

    fun getCurrentMonthYear(): String {
        val sdf = SimpleDateFormat("MM/yyyy", locale)
        return sdf.format(Date())
    }

    fun getMonthYear(millis: Long): String {
        val sdf = SimpleDateFormat("MM/yyyy", locale)
        return sdf.format(Date(millis))
    }

    fun currentMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        return start to cal.timeInMillis
    }

    fun isSameDay(millis1: Long, millis2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = millis1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = millis2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun isThisMonth(millis: Long): Boolean {
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH)
        cal.timeInMillis = millis
        return cal.get(Calendar.YEAR) == currentYear && cal.get(Calendar.MONTH) == currentMonth
    }

    fun relativeDayLabel(millis: Long): String {
        val now = System.currentTimeMillis()
        return when {
            isSameDay(millis, now) -> "Hôm nay"
            isSameDay(millis, now - 86_400_000L) -> "Hôm qua"
            else -> formatDate(millis)
        }
    }
}
