package app.scriptly.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// iOS-like palette: grouped background, white cards, system blue.
private val Light = lightColorScheme(
    primary = Color(0xFF007AFF), background = Color(0xFFF2F2F7), surface = Color.White,
    onBackground = Color.Black, onSurface = Color.Black, surfaceVariant = Color(0xFFE5E5EA), onSurfaceVariant = Color(0xFF8E8E93))
private val Dark = darkColorScheme(
    primary = Color(0xFF0A84FF), background = Color.Black, surface = Color(0xFF1C1C1E),
    onBackground = Color.White, onSurface = Color.White, surfaceVariant = Color(0xFF2C2C2E), onSurfaceVariant = Color(0xFF8E8E93))

@Composable
fun ScriptlyTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = if (dark) Dark else Light,
    shapes = Shapes(medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(22.dp)),
    content = content,
)
