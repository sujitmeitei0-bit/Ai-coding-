package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val SheharMartShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SheharMartTheme(
    darkTheme: Boolean = false,
    primaryBrandColor: Color = IndigoPrimary,
    secondaryBrandColor: Color = SaffronAccent,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryBrandColor,
            onPrimary = Color.White,
            secondary = secondaryBrandColor,
            onSecondary = Color.White,
            tertiary = EmeraldSuccess,
            background = DarkCanvas,
            onBackground = TextPrimaryDark,
            surface = DarkSurface,
            onSurface = TextPrimaryDark,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = TextSecondaryDark,
            outline = Color(0xFF334155),
        )
    } else {
        lightColorScheme(
            primary = primaryBrandColor,
            onPrimary = Color.White,
            secondary = secondaryBrandColor,
            onSecondary = Color.White,
            tertiary = EmeraldSuccess,
            background = LightCanvas,
            onBackground = TextPrimaryLight,
            surface = LightSurface,
            onSurface = TextPrimaryLight,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = TextSecondaryLight,
            outline = Color(0xFFE2E8F0),
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SheharMartTypography,
        shapes = SheharMartShapes,
        content = content,
    )
}
