package com.example.composejob.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneOffset

class FormatTest {
    private fun millis(text: String) = LocalDateTime.parse(text).toInstant(ZoneOffset.UTC).toEpochMilli()

    private fun ago(text: String) = formatAgo(millis(text), millis("2026-03-12T10:00"), ZoneOffset.UTC)

    @Test
    fun groupsThousandsInPrices() {
        assertEquals("GH₵ 80", formatCedis(80))
        assertEquals("GH₵ 12,500", formatCedis(12_500))
    }

    @Test
    fun describesHowLongAgo() {
        assertEquals("Just now", ago("2026-03-12T10:00:30")) // a clock running fast
        assertEquals("5 min ago", ago("2026-03-12T09:55"))
        assertEquals("9 h ago", ago("2026-03-12T01:00"))
        assertEquals("Yesterday", ago("2026-03-11T23:00"))
        assertEquals("1 Mar", ago("2026-03-01T10:00"))
        assertEquals("31 Dec 2025", ago("2025-12-31T10:00"))
    }
}
