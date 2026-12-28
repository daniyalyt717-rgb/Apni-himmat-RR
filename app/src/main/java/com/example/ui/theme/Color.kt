package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Official Apni Himmat RR Brand Palette
val MidnightNavy = Color(0xFF0B1120)
val MidnightNavySurface = Color(0xFF111A2E)
val MidnightNavyElevated = Color(0xFF17233C)
val DeepEmerald = Color(0xFF06373A)
val RoyalEmerald = Color(0xFF0F766E)
val EmeraldGlow = Color(0xFF14B8A6)
val ChampagneGold = Color(0xFFD4AF37)
val SoftGold = Color(0xFFE8CE72)
val Ivory = Color(0xFFF8F9FA)
val SoftIvoryCard = Color(0xFFFFFFFF)
val IvoryContainer = Color(0xFFEBF3F2)
val PureWhite = Color(0xFFFFFFFF)

val TextDarkPrimary = Color(0xFF0B1120)
val TextDarkSecondary = Color(0xFF475569)
val TextLightPrimary = Color(0xFFF8F9FA)
val TextLightSecondary = Color(0xFFB4C2D4)

val SuccessGreen = Color(0xFF10B981)
val WarningAmber = Color(0xFFF59E0B)
val ErrorCrimson = Color(0xFFDC2626)
val SoftErrorBg = Color(0xFFFEE2E2)
val DarkBorder = Color(0xFF24324B)
val LightBorder = Color(0xFFDCE4E8)

fun parseHexColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        val clean = hex.trim().removePrefix("#")
        val value = clean.toLong(16)
        when (clean.length) {
            6 -> Color(value or 0xFF000000L)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
