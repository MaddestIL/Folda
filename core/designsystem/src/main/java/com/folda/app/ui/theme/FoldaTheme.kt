package com.folda.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val FoldaLight = lightColorScheme(
    primary = Color(0xFF12694E), onPrimary = Color.White, primaryContainer = Color(0xFFC0F1D9),
    onPrimaryContainer = Color(0xFF002114), secondary = Color(0xFF52645A),
    tertiary = Color(0xFF536277), tertiaryContainer = Color(0xFFD8E3F8),
    surface = Color(0xFFF7FAF7), surfaceVariant = Color(0xFFE0E7E1),
)
private val FoldaDark = darkColorScheme(
    primary = Color(0xFF97E6C1), onPrimary = Color(0xFF003825), primaryContainer = Color(0xFF214C3C),
    onPrimaryContainer = Color(0xFFB3F2D1), secondary = Color(0xFFB7CCBE),
    tertiary = Color(0xFFB8C7E0), tertiaryContainer = Color(0xFF3B485D),
)
private val FoldaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun FoldaTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        dark -> FoldaDark
        else -> FoldaLight
    }
    MaterialTheme(colorScheme = colors, typography = Typography(), shapes = FoldaShapes, content = content)
}
