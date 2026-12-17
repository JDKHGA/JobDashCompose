package com.example.composejob.ui

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatCedis(amount: Long): String = "GH₵ " + String.format(Locale.US, "%,d", amount)

/** Short enough for a list, e.g. "5 min ago" or "12 Mar". */
fun formatAgo(
    millis: Long,
    now: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault()
): String {
    val minutes = (now - millis) / 60_000
    val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        date == today -> "${minutes / 60} h ago"
        date == today.minusDays(1) -> "Yesterday"
        else -> formatDate(date, today)
    }
}

/** The heading above a day's messages. */
fun formatDay(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
    today -> "Today"
    today.minusDays(1) -> "Yesterday"
    else -> formatDate(date, today)
}

private fun formatDate(date: LocalDate, today: LocalDate): String {
    val pattern = if (date.year == today.year) "d MMM" else "d MMM yyyy"
    return date.format(DateTimeFormatter.ofPattern(pattern, Locale.UK))
}

fun localDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

fun formatTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm", Locale.UK))
