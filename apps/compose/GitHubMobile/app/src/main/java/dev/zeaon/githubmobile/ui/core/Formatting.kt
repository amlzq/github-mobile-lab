package dev.zeaon.githubmobile.ui.core

import kotlin.math.roundToInt

/**
 * Formats a count the way GitHub mobile does: `812`, `8.8k`, `23k`, `1.2m`.
 */
fun formatCompactCount(count: Int): String = when {
    count < 1_000 -> "$count"
    count < 10_000 -> "${"%.1f".format(count / 1_000.0)}k"
    count < 1_000_000 -> "${count / 1_000}k"
    count < 10_000_000 -> "${"%.1f".format(count / 1_000_000.0)}m"
    else -> "${count / 1_000_000}m"
}

/**
 * Compact relative time used by result rows: `now`, `5m`, `3d`, `2mo`, `1y`.
 *
 * @param timestampMillis creation time as epoch milliseconds
 * @param nowMillis current time, injectable for tests
 */
fun timeAgo(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val diffMinutes = (nowMillis - timestampMillis) / 60_000
    val diffHours = (nowMillis - timestampMillis) / 3_600_000
    val diffDays = (nowMillis - timestampMillis) / 86_400_000
    return when {
        diffMinutes < 1 -> "now"
        diffMinutes < 60 -> "${diffMinutes}m"
        diffHours < 24 -> "${diffHours}h"
        diffDays < 30 -> "${diffDays}d"
        else -> {
            val months = (diffDays / 30.0).roundToLong()
            if (months < 12) "${months}mo" else "${(months / 12.0).roundToLong()}y"
        }
    }
}

private fun Double.roundToLong(): Long = this.roundToInt().toLong()