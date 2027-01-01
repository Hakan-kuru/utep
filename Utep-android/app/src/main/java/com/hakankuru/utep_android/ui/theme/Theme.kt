package com.hakankuru.utep_android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Dinamik renk kapalı: marka rengi her cihazda aynı kalır.
private val LightColors = lightColorScheme(
    primary = Violet600,
    onPrimary = Neutral0,
    primaryContainer = Violet100,
    onPrimaryContainer = Violet900,
    secondary = Cyan600,
    onSecondary = Neutral0,
    secondaryContainer = Cyan100,
    onSecondaryContainer = Cyan600,
    tertiary = Coral600,
    onTertiary = Neutral0,
    tertiaryContainer = Coral100,
    onTertiaryContainer = Coral600,
    error = Red600,
    onError = Neutral0,
    errorContainer = Red100,
    onErrorContainer = Red600,
    background = Lavender50,
    onBackground = Ink900,
    surface = Neutral0,
    onSurface = Ink900,
    surfaceVariant = Lavender100,
    onSurfaceVariant = Lavender500,
    outline = Lavender200,
    outlineVariant = Lavender200,
)

private val DarkColors = darkColorScheme(
    primary = Violet200,
    onPrimary = Violet900,
    primaryContainer = Violet800,
    onPrimaryContainer = Violet100,
    secondary = Cyan200,
    onSecondary = Cyan800,
    secondaryContainer = Cyan800,
    onSecondaryContainer = Cyan100,
    tertiary = Coral200,
    onTertiary = Coral800,
    tertiaryContainer = Coral800,
    onTertiaryContainer = Coral100,
    error = Red200,
    onError = Red800,
    errorContainer = Red800,
    onErrorContainer = Red100,
    background = Dark0,
    onBackground = Dark900,
    surface = Dark50,
    onSurface = Dark900,
    surfaceVariant = Dark100,
    onSurfaceVariant = Dark500,
    outline = Dark200,
    outlineVariant = Dark200,
)

// Marka tokenları: Material şemasında karşılığı olmayan renkler (başarı, uyarı).
data class UtepColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
)

private val LightUtepColors = UtepColors(
    success = Green600,
    successContainer = Green100,
    warning = Orange600,
    warningContainer = Orange100,
)

private val DarkUtepColors = UtepColors(
    success = Green200,
    successContainer = Green800,
    warning = Orange200,
    warningContainer = Orange800,
)

val LocalUtepColors = staticCompositionLocalOf { LightUtepColors }

@Composable
fun UtepTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalUtepColors provides if (darkTheme) DarkUtepColors else LightUtepColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = UtepTypography,
            shapes = UtepShapes,
            content = content,
        )
    }
}

// Eski çağrı noktası için ad: MainActivity bu adı kullanır.
@Composable
fun UtepandroidTheme(content: @Composable () -> Unit) = UtepTheme(content = content)
