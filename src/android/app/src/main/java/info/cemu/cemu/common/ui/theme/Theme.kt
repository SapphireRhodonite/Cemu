package info.cemu.cemu.common.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import info.cemu.cemu.R

@Immutable
data class WatermelonColors(
    val isDark: Boolean,
    val page: Color,
    val bg: Color,
    val surf: Color,
    val surf2: Color,
    val line: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val green: Color,
    val greenText: Color,
    val greenSoft: Color,
    val red: Color,
    val redFill: Color,
    val flesh: Color,
    val seed: Color,
    val warn: Color,
    val warnSoft: Color,
    val edge: Color,
    val outline: Color,
    val fill: Color,
    val padKey: Color,
    val scrim: Color,
    val snack: Color,
    val snackInk: Color,
)

val WatermelonDark = WatermelonColors(
    isDark = true,
    page = Color(0xFF0D0C10),
    bg = Color(0xFF141317),
    surf = Color(0xFF1E1D24),
    surf2 = Color(0xFF2A2833),
    line = Color(0xFF302E38),
    ink = Color(0xFFF6F5F3),
    ink2 = Color(0xFFB3B1BD),
    ink3 = Color(0xFF9A98A4),
    green = Color(0xFF6FBF4A),
    greenText = Color(0xFF8FD46B),
    greenSoft = Color(0xFF22311F),
    red = Color(0xFFF44336),
    redFill = Color(0xFFD32F2F),
    flesh = Color(0xFFFF6B6B),
    seed = Color(0xFFFF6B6B),
    warn = Color(0xFFF2B33D),
    warnSoft = Color(0xFF3A2E16),
    edge = Color(0xFF74727F),
    outline = Color(0xFF46444F),
    fill = Color(0xFF6FBF4A),
    padKey = Color(0xFF74727F),
    scrim = Color(0x9E08070A),
    snack = Color(0xFFF6F5F3),
    snackInk = Color(0xFF141317),
)

val WatermelonLight = WatermelonColors(
    isDark = false,
    page = Color(0xFFE6EFDD),
    bg = Color(0xFFF4FAEE),
    surf = Color(0xFFFFFFFF),
    surf2 = Color(0xFFE3F0D8),
    line = Color(0xFFD6E3CC),
    ink = Color(0xFF16241A),
    ink2 = Color(0xFF3D4E40),
    ink3 = Color(0xFF5E6E60),
    green = Color(0xFF4E9F36),
    greenText = Color(0xFF276A23),
    greenSoft = Color(0xFFDDF0CF),
    red = Color(0xFFE53935),
    redFill = Color(0xFFD32F2F),
    flesh = Color(0xFFC8372F),
    seed = Color(0xFF16241A),
    warn = Color(0xFF8A5800),
    warnSoft = Color(0xFFFBEFD3),
    edge = Color(0xFF768870),
    outline = Color(0xFFC4D4B8),
    fill = Color(0xFF2F7A2A),
    padKey = Color(0xFF5E6E60),
    scrim = Color(0x6B16241A),
    snack = Color(0xFF16241A),
    snackInk = Color(0xFFF4FAEE),
)

val MelonRind = Color(0xFF2F7A2A)
val MelonWhite = Color(0xFFCDEBB8)
val MelonFlesh = Color(0xFFF25C5C)

val LocalWatermelonColors = staticCompositionLocalOf { WatermelonDark }

val MPlusRounded = FontFamily(
    Font(R.font.mplus_rounded_1c_regular, FontWeight.Normal),
    Font(R.font.mplus_rounded_1c_medium, FontWeight.Medium),
    Font(R.font.mplus_rounded_1c_bold, FontWeight.Bold),
    Font(R.font.mplus_rounded_1c_extrabold, FontWeight.ExtraBold),
)

private fun typography(): Typography {
    val base = Typography()
    fun TextStyle.rounded() = copy(fontFamily = MPlusRounded)
    return Typography(
        displayLarge = base.displayLarge.rounded(),
        displayMedium = base.displayMedium.rounded(),
        displaySmall = base.displaySmall.rounded(),
        headlineLarge = base.headlineLarge.rounded().copy(fontWeight = FontWeight.ExtraBold),
        headlineMedium = base.headlineMedium.rounded().copy(fontWeight = FontWeight.ExtraBold),
        headlineSmall = base.headlineSmall.rounded().copy(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp),
        titleLarge = base.titleLarge.rounded().copy(fontWeight = FontWeight.ExtraBold, fontSize = 20.sp),
        titleMedium = base.titleMedium.rounded().copy(fontWeight = FontWeight.Bold),
        titleSmall = base.titleSmall.rounded().copy(fontWeight = FontWeight.Bold),
        bodyLarge = base.bodyLarge.rounded(),
        bodyMedium = base.bodyMedium.rounded(),
        bodySmall = base.bodySmall.rounded(),
        labelLarge = base.labelLarge.rounded().copy(fontWeight = FontWeight.Bold),
        labelMedium = base.labelMedium.rounded().copy(fontWeight = FontWeight.Bold),
        labelSmall = base.labelSmall.rounded().copy(fontWeight = FontWeight.Bold),
    )
}

private val WatermelonShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

private fun WatermelonColors.toColorScheme() = if (isDark) {
    darkColorScheme(
        primary = fill,
        onPrimary = Color(0xFF10210A),
        primaryContainer = greenSoft,
        onPrimaryContainer = greenText,
        secondary = greenText,
        onSecondary = Color(0xFF10210A),
        secondaryContainer = greenSoft,
        onSecondaryContainer = greenText,
        tertiary = flesh,
        onTertiary = Color(0xFF141317),
        error = red,
        onError = Color.White,
        background = bg,
        onBackground = ink,
        surface = bg,
        onSurface = ink,
        surfaceVariant = surf2,
        onSurfaceVariant = ink2,
        surfaceContainerLowest = bg,
        surfaceContainerLow = surf,
        surfaceContainer = bg,
        surfaceContainerHigh = surf,
        surfaceContainerHighest = surf2,
        inverseSurface = snack,
        inverseOnSurface = snackInk,
        outline = edge,
        outlineVariant = outline,
        scrim = Color(0xFF08070A),
    )
} else {
    lightColorScheme(
        primary = fill,
        onPrimary = Color.White,
        primaryContainer = greenSoft,
        onPrimaryContainer = greenText,
        secondary = greenText,
        onSecondary = Color.White,
        secondaryContainer = greenSoft,
        onSecondaryContainer = greenText,
        tertiary = flesh,
        onTertiary = Color.White,
        error = red,
        onError = Color.White,
        background = bg,
        onBackground = ink,
        surface = bg,
        onSurface = ink,
        surfaceVariant = surf2,
        onSurfaceVariant = ink2,
        surfaceContainerLowest = surf,
        surfaceContainerLow = surf,
        surfaceContainer = bg,
        surfaceContainerHigh = surf,
        surfaceContainerHighest = surf2,
        inverseSurface = snack,
        inverseOnSurface = snackInk,
        outline = edge,
        outlineVariant = outline,
        scrim = Color(0xFF16241A),
    )
}

@Composable
fun CemuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) WatermelonDark else WatermelonLight
    CompositionLocalProvider(LocalWatermelonColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(),
            typography = typography(),
            shapes = WatermelonShapes,
            content = content,
        )
    }
}

object Watermelon {
    val colors: WatermelonColors
        @Composable get() = LocalWatermelonColors.current
}
