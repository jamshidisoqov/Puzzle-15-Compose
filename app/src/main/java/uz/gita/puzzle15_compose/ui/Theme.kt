package uz.gita.puzzle15_compose.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// "Paper & clay": warm paper, terracotta tiles, charcoal ink. Calm, tactile, grown-up.
val Paper = Color(0xFFF4EFE6)
val Sand = Color(0xFFE8DCC8)
val Ink = Color(0xFF23201C)
val InkSoft = Color(0xFF6F675D)
val Clay = Color(0xFFD9673E)
val ClayDeep = Color(0xFFB54E2A)
val Sage = Color(0xFF7C9A78)
val Mustard = Color(0xFFE3A93B)
val Card = Color(0xFFFFFCF6)

private val scheme = lightColorScheme(
    primary = Clay, onPrimary = Color.White, secondary = Sage,
    background = Paper, onBackground = Ink, surface = Card, onSurface = Ink,
    surfaceVariant = Sand, onSurfaceVariant = Ink, outline = Ink,
)

private val type = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black, fontSize = 64.sp, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 40.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 30.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontSize = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 0.6.sp),
)

@Composable
fun SlideTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = type) {
        CompositionLocalProvider(LocalContentColor provides Ink, content = content)
    }
}

fun fmt(ms: Long) = (ms / 1000).let { "%d:%02d".format(it / 60, it % 60) }
