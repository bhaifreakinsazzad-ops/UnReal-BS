package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val UnRealLightColorScheme = lightColorScheme(
    primary = VioletPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = VioletLight,
    onPrimaryContainer = InkPrimary,
    secondary = EmeraldAccent,
    onSecondary = ObsidianBase,
    secondaryContainer = EmeraldLight,
    onSecondaryContainer = EmeraldStrong,
    tertiary = GoldAccent,
    onTertiary = ObsidianBase,
    tertiaryContainer = GoldTintBg,
    onTertiaryContainer = GoldDeep,
    background = VioletSoftBg,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextMuted,
    outline = BorderGray,
    outlineVariant = BorderGray,
    error = DangerRed,
    onError = SurfaceWhite,
    errorContainer = DangerLight,
    onErrorContainer = DangerRed
)

@Composable
fun UnRealTheme(
    isBangla: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = UnRealLightColorScheme,
        typography = appTypography(isBangla),
        shapes = AppShapes,
        content = content
    )
}
