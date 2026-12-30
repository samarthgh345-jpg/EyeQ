package com.eyeq.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.eyeq.app.core.datastore.UserSettings
import com.eyeq.app.core.utils.LocalEyeQHighContrast
import com.eyeq.app.core.utils.LocalEyeQSettings

private val EyeQLightColorScheme = lightColorScheme(
    primary = EyeQColors.PurpleButton,
    onPrimary = Color.White,
    secondary = EyeQColors.LogoBlueRing,
    onSecondary = Color.White,
    tertiary = EyeQColors.PrimaryBtnStart,
    background = EyeQColors.BackgroundMintTop,
    onBackground = EyeQColors.TextPrimary,
    surface = Color.White,
    onSurface = EyeQColors.TextPrimary,
    error = EyeQColors.FeedbackWrongRed,
    onError = Color.White
)

private val EyeQHighContrastColorScheme = lightColorScheme(
    primary = Color(0xFF3E00A3),
    onPrimary = Color.White,
    secondary = Color(0xFF005A8D),
    onSecondary = Color.White,
    tertiary = Color(0xFF00875A),
    background = Color(0xFFEAFBF7),
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    error = Color(0xFFB71C1C),
    onError = Color.White
)

@Composable
fun EyeQTheme(
    settings: UserSettings = UserSettings(),
    content: @Composable () -> Unit
) {
    val isHighContrast = settings.themeMode == "high_contrast"
    val colorScheme = if (isHighContrast) EyeQHighContrastColorScheme else EyeQLightColorScheme
    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = (baseDensity.fontScale * settings.textScale).coerceIn(0.8f, 2.0f)
    )

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalEyeQSettings provides settings,
        LocalEyeQHighContrast provides isHighContrast
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EyeQTypography,
            content = content
        )
    }
}
