package com.example.uptencuentra.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = UptPrimary,
    onPrimary = UptOnPrimary,
    secondary = UptSecondary,
    background = UptBackground,
    surface = UptSurface,
    onBackground = Color(0xFF292526),
    onSurface = Color(0xFF292526),
    onSurfaceVariant = Color(0xFF696164),
    primaryContainer = Color(0xFFF6E6E8),
    onPrimaryContainer = Color(0xFF68212A),
    secondaryContainer = Color(0xFFE5EFEC),
    onSecondaryContainer = Color(0xFF2B4C45),
    surfaceVariant = Color(0xFFF0EBE8),
    surfaceContainer = UptSurface,
    surfaceContainerLow = UptSurface,
    surfaceContainerHighest = Color(0xFFF0EBE8),
    outline = Color(0xFF998D90),
    outlineVariant = Color(0xFFE5DDDA)
)

@Composable
fun UPTEncuentraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        shapes = Shapes(small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp)),
        content = content
    )
}
