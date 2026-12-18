package dev.zeaon.githubmobile.ui.core

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattingTest {

    @Test
    fun `formatCompactCount matches GitHub mobile formatting`() {
        assertEquals("0", formatCompactCount(0))
        assertEquals("812", formatCompactCount(812))
        assertEquals("999", formatCompactCount(999))
        assertEquals("1.0k", formatCompactCount(1_000))
        assertEquals("8.8k", formatCompactCount(8_800))
        assertEquals("9.9k", formatCompactCount(9_949))
        assertEquals("23k", formatCompactCount(23_400))
        assertEquals("999k", formatCompactCount(999_400))
        assertEquals("1.0m", formatCompactCount(1_000_000))
        assertEquals("1.2m", formatCompactCount(1_200_000))
        assertEquals("23m", formatCompactCount(23_000_000))
    }

    @Test
    fun `timeAgo renders compact relative time`() {
        val now = 1_700_000_000_000L
        assertEquals("now", timeAgo(now - 30_000, now))
        assertEquals("5m", timeAgo(now - 5 * 60_000, now))
        assertEquals("3h", timeAgo(now - 3 * 3_600_000, now))
        assertEquals("2d", timeAgo(now - 2 * 86_400_000, now))
        assertEquals("2mo", timeAgo(now - 60 * 86_400_000L, now))
        assertEquals("1y", timeAgo(now - 400 * 86_400_000L, now))
    }
}