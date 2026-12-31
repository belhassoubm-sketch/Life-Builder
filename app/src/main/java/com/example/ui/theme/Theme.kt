package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.stringsFor

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

private val LightColors = lightColorScheme(
    primary = TealPrimary,
    onPrimary = SoftWhiteCard,
    primaryContainer = TealContainer,
    onPrimaryContainer = TealOnContainer,
    secondary = AmberAccent,
    onSecondary = SoftWhiteCard,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = InkPrimary,
    tertiary = SageSuccess,
    onTertiary = SoftWhiteCard,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = InkPrimary,
    background = IvoryCanvas,
    onBackground = InkPrimary,
    surface = SoftWhiteCard,
    onSurface = InkPrimary,
    surfaceVariant = IvoryMuted,
    onSurfaceVariant = InkSecondary,
    outline = IvoryBorder,
    outlineVariant = Color(0xFFECE9E2),
    error = CoralAlert,
    onError = SoftWhiteCard,
    errorContainer = CoralContainer,
    onErrorContainer = CoralAlert
)

private val DarkColors = darkColorScheme(
    primary = LuminousTeal,
    onPrimary = ObsidianCanvas,
    primaryContainer = LuminousTealContainer,
    onPrimaryContainer = LuminousTeal,
    secondary = DarkAmber,
    onSecondary = ObsidianCanvas,
    secondaryContainer = Color(0xFF332818),
    onSecondaryContainer = DarkAmber,
    tertiary = DarkSage,
    onTertiary = ObsidianCanvas,
    tertiaryContainer = Color(0xFF173026),
    onTertiaryContainer = DarkSage,
    background = ObsidianCanvas,
    onBackground = DarkInkPrimary,
    surface = ObsidianSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF202A36),
    error = DarkCoral,
    onError = ObsidianCanvas,
    errorContainer = Color(0xFF3A1F20),
    onErrorContainer = DarkCoral
)

private fun Color(hex: Long) = androidx.compose.ui.graphics.Color(hex)

val LifeBuilderShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }
val LocalAppStrings = staticCompositionLocalOf<AppStrings> { error("AppStrings not provided") }

@Composable
fun LifeBuilderTheme(
    language: AppLanguage = AppLanguage.EN,
    themeMode: ThemeMode = ThemeMode.LIGHT,
    forceDark: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = forceDark || when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = stringsFor(language)

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = if (useDark) DarkColors else LightColors,
            typography = lifeBuilderTypography(isRtlArabic = language.isRtl),
            shapes = LifeBuilderShapes,
            content = content
        )
    }
}
