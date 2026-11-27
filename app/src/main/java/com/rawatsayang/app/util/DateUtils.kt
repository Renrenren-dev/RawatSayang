package com.rawatsayang.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val locale: Locale = Locale.forLanguageTag("id-ID")

    fun formatFull(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", locale).format(Date(millis))

    fun formatDay(millis: Long): String =
        SimpleDateFormat("EEE, dd MMM yyyy", locale).format(Date(millis))

    fun startOfDay(millis: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = millis
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    /** Waktu [hour]:[minute] pada [daysAgo] hari yang lalu. */
    fun daysAgo(daysAgo: Int, hour: Int = 7, minute: Int = 30): Long {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, -daysAgo)
        c.set(Calendar.HOUR_OF_DAY, hour)
        c.set(Calendar.MINUTE, minute)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun fmt(value: Double): String = String.format(locale, "%.1f", value)
}
