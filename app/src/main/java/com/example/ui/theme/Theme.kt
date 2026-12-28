package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

val ApniHimmatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ApniHimmatRRTheme(
    darkTheme: Boolean = true,
    languageCode: String = "en",
    brandPrimaryHex: String? = null,
    brandAccentHex: String? = null,
    brandNavyHex: String? = null,
    content: @Composable () -> Unit
) {
    val primaryColor = parseHexColor(brandPrimaryHex, RoyalEmerald)
    val accentColor = parseHexColor(brandAccentHex, ChampagneGold)
    val navyColor = parseHexColor(brandNavyHex, MidnightNavy)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = EmeraldGlow,
            onPrimary = navyColor,
            primaryContainer = DeepEmerald,
            onPrimaryContainer = TextLightPrimary,
            secondary = accentColor,
            onSecondary = navyColor,
            secondaryContainer = Color(0xFF2B2613),
            onSecondaryContainer = SoftGold,
            tertiary = primaryColor,
            onTertiary = PureWhite,
            background = navyColor,
            onBackground = TextLightPrimary,
            surface = MidnightNavySurface,
            onSurface = TextLightPrimary,
            surfaceVariant = MidnightNavyElevated,
            onSurfaceVariant = TextLightSecondary,
            outline = DarkBorder,
            outlineVariant = Color(0xFF1E2A40),
            error = Color(0xFFF87171),
            onError = navyColor,
            errorContainer = Color(0xFF451A1A),
            onErrorContainer = Color(0xFFFECACA),
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = PureWhite,
            primaryContainer = IvoryContainer,
            onPrimaryContainer = DeepEmerald,
            secondary = accentColor,
            onSecondary = navyColor,
            secondaryContainer = Color(0xFFFAF2D4),
            onSecondaryContainer = Color(0xFF5C4706),
            tertiary = DeepEmerald,
            onTertiary = PureWhite,
            background = Ivory,
            onBackground = TextDarkPrimary,
            surface = SoftIvoryCard,
            onSurface = TextDarkPrimary,
            surfaceVariant = Color(0xFFEEF2F6),
            onSurfaceVariant = TextDarkSecondary,
            outline = LightBorder,
            outlineVariant = Color(0xFFE7EDF0),
            error = ErrorCrimson,
            onError = PureWhite,
            errorContainer = SoftErrorBg,
            onErrorContainer = Color(0xFF7F1D1D),
        )
    }

    val layoutDirection = if (languageCode == "ur" || languageCode == "ar") {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypographyForLanguage(languageCode),
            shapes = ApniHimmatShapes,
            content = content
        )
    }
}
