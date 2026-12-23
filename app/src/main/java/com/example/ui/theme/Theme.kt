package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val BecharLightColorScheme = lightColorScheme(
    primary = BecharGreen,
    onPrimary = BecharWhite,
    primaryContainer = BecharMintSoft,
    onPrimaryContainer = BecharDeepTeal,
    secondary = BecharDeepTeal,
    onSecondary = BecharWhite,
    secondaryContainer = BecharMint,
    onSecondaryContainer = BecharInk,
    tertiary = BecharGold,
    onTertiary = BecharGoldText,
    background = BecharBg,
    onBackground = BecharInk,
    surface = BecharWhite,
    onSurface = BecharInk,
    surfaceVariant = BecharMintNav,
    onSurfaceVariant = BecharMuted,
    outline = BecharBorder,
    outlineVariant = BecharLine,
    error = BecharError,
    onError = BecharWhite,
    errorContainer = BecharErrorContainer,
    onErrorContainer = BecharError
)

private val BecharShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BecharYouthTheme(
    isArabic: Boolean = true,
    content: @Composable () -> Unit
) {
    val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = BecharLightColorScheme,
            typography = buildAppTypography(isArabic),
            shapes = BecharShapes,
            content = content
        )
    }
}
