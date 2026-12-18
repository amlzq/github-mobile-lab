package dev.zeaon.githubmobile.ui.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * GitHub linguist colors for the most common languages.
 */
private val languageColors: Map<String, Color> = mapOf(
    "dart" to Color(0xFF00B4AB),
    "java" to Color(0xFFB07219),
    "python" to Color(0xFF3572A5),
    "javascript" to Color(0xFFF1E05A),
    "typescript" to Color(0xFF3178C6),
    "c" to Color(0xFF555555),
    "c++" to Color(0xFFF34B7D),
    "c#" to Color(0xFF178600),
    "go" to Color(0xFF00ADD8),
    "rust" to Color(0xFFDEA584),
    "kotlin" to Color(0xFFA97BFF),
    "swift" to Color(0xFFF05138),
    "ruby" to Color(0xFF701516),
    "php" to Color(0xFF4F5D95),
    "html" to Color(0xFFE34C26),
    "css" to Color(0xFF563D7C),
    "shell" to Color(0xFF89E051),
    "objective-c" to Color(0xFF438EFF),
)

/** Fallback dot color, matching GitHub's neutral grey. */
private val NeutralGrey = Color(0xFF8B949E)

/**
 * Dot color for a language label; falls back to neutral grey.
 */
fun languageColor(language: String?): Color =
    language?.let { languageColors[it.lowercase()] } ?: NeutralGrey

/**
 * Parses a GitHub label color (`rrggbb`, with or without `#`) into a [Color].
 */
fun colorFromHex(hex: String): Color {
    val normalized = hex.removePrefix("#")
    if (normalized.length != 6) return NeutralGrey
    val value = normalized.toLongOrNull(radix = 16) ?: return NeutralGrey
    return Color(value or 0xFF000000L)
}

/**
 * Readable foreground (black/white) for a colored background chip.
 */
fun contrastOn(background: Color): Color =
    if (background.luminance() > 0.5) Color.Black else Color.White