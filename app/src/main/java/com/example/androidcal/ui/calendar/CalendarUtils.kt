package com.example.androidcal.ui.calendar

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun formatDate(calendar: Calendar, pattern: String): String {
    val sdf = SimpleDateFormat(pattern, Locale.getDefault())
    return sdf.format(calendar.time)
}

fun formatTime(calendar: Calendar): String {
    return formatDate(calendar, "HH:mm")
}

fun formatTime(timeInMillis: Long): String {
    val calendar = Calendar.getInstance().apply {
        this.timeInMillis = timeInMillis
    }
    return formatTime(calendar)
}

fun getDaysInMonth(calendar: Calendar): Int {
    return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
}

fun getFirstDayOfMonth(calendar: Calendar): Int {
    val cal = calendar.clone() as Calendar
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return cal.get(Calendar.DAY_OF_WEEK)
}

fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
            cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
}

fun isToday(calendar: Calendar): Boolean {
    return isSameDay(calendar, Calendar.getInstance())
}

fun getMonthName(calendar: Calendar): String {
    return formatDate(calendar, "MMMM yyyy")
}

fun getYearName(calendar: Calendar): String {
    return formatDate(calendar, "yyyy")
}

fun getWeekRange(calendar: Calendar): Pair<Calendar, Calendar> {
    val cal = calendar.clone() as Calendar
    cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
    val start = cal.clone() as Calendar
    cal.add(Calendar.DAY_OF_WEEK, 6)
    val end = cal.clone() as Calendar
    return start to end
}

fun getStartOfDay(calendar: Calendar): Long {
    val cal = calendar.clone() as Calendar
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

fun getEndOfDay(calendar: Calendar): Long {
    val cal = calendar.clone() as Calendar
    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    return cal.timeInMillis
}
