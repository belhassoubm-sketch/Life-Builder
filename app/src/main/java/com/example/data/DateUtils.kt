package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private fun isoFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayIso(): String = isoFormat().format(Date())

    fun offsetDaysIso(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return isoFormat().format(cal.time)
    }

    fun currentMonthPrefix(): String = todayIso().substring(0, 7)

    fun formatReadableDate(iso: String, langCode: String): String {
        val parsed = runCatching { isoFormat().parse(iso) }.getOrNull() ?: return iso
        val locale = when (langCode) {
            "fr" -> Locale.FRENCH
            "ar", "dar" -> Locale("ar", "MA")
            else -> Locale.ENGLISH
        }
        return SimpleDateFormat("EEEE, d MMM", locale).format(parsed)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    fun formatShortDay(iso: String, langCode: String): String {
        val parsed = runCatching { isoFormat().parse(iso) }.getOrNull() ?: return iso
        val locale = when (langCode) {
            "fr" -> Locale.FRENCH
            "ar", "dar" -> Locale("ar", "MA")
            else -> Locale.ENGLISH
        }
        return SimpleDateFormat("EEE", locale).format(parsed)
    }

    fun dayNumber(iso: String): String = iso.takeLast(2).trimStart('0').ifEmpty { "0" }

    fun monthYearLabel(langCode: String): String {
        val locale = when (langCode) {
            "fr" -> Locale.FRENCH
            "ar", "dar" -> Locale("ar", "MA")
            else -> Locale.ENGLISH
        }
        return SimpleDateFormat("MMMM yyyy", locale).format(Date())
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    fun weekDatesIso(anchorIso: String = todayIso()): List<String> {
        val cal = Calendar.getInstance()
        runCatching { isoFormat().parse(anchorIso) }.getOrNull()?.let { cal.time = it }
        cal.firstDayOfWeek = Calendar.MONDAY
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val delta = if (dayOfWeek == Calendar.SUNDAY) -6 else Calendar.MONDAY - dayOfWeek
        cal.add(Calendar.DAY_OF_YEAR, delta)
        return List(7) { idx ->
            val copy = cal.clone() as Calendar
            copy.add(Calendar.DAY_OF_YEAR, idx)
            isoFormat().format(copy.time)
        }
    }

    fun currentMonthGridIso(): List<String> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val yearMonth = SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
        return (1..maxDay).map { day -> "$yearMonth-${day.toString().padStart(2, '0')}" }
    }

    fun greetingHourBucket(): Int {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> 0
            hour < 18 -> 1
            else -> 2
        }
    }
}
