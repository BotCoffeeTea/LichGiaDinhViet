package vn.lichgiadinhviet.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.lichgiadinhviet.app.data.repository.ThemeMode

/** Official Vietnamese heritage palette (Technical Specification 10.1). */
object HeritageColors {
    val Ivory = Color(0xFFE9D7B5)
    val EarthBrown = Color(0xFF806044)
    val InkBrown = Color(0xFF382B20)
    val Vermilion = Color(0xFFA83C32)
    val MossGreen = Color(0xFF53634B)
    val RiceGold = Color(0xFFD6B66D)
    val Paper = Color(0xFFF8F1E1)
    val PaperDark = Color(0xFFF1E6CF)
}

private val HeritageLight = lightColorScheme(
    primary = HeritageColors.Vermilion,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3D9D2),
    onPrimaryContainer = Color(0xFF4A110C),
    secondary = HeritageColors.MossGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE6D5),
    onSecondaryContainer = Color(0xFF1C2A17),
    tertiary = HeritageColors.EarthBrown,
    onTertiary = Color.White,
    tertiaryContainer = HeritageColors.Ivory,
    onTertiaryContainer = HeritageColors.InkBrown,
    background = HeritageColors.Paper,
    onBackground = HeritageColors.InkBrown,
    surface = Color(0xFFFFFBF3),
    onSurface = HeritageColors.InkBrown,
    surfaceVariant = HeritageColors.PaperDark,
    onSurfaceVariant = Color(0xFF5B4735),
    outline = Color(0xFFA08B72),
    error = Color(0xFFB3261E),
)

private val HeritageDark = darkColorScheme(
    primary = Color(0xFFE9A99A),
    onPrimary = Color(0xFF4A110C),
    primaryContainer = Color(0xFF7A2A22),
    onPrimaryContainer = Color(0xFFF6DCD5),
    secondary = Color(0xFFA9C3A1),
    onSecondary = Color(0xFF1C2A17),
    secondaryContainer = Color(0xFF36452F),
    onSecondaryContainer = Color(0xFFDCE6D5),
    tertiary = Color(0xFFDCC09A),
    onTertiary = Color(0xFF3E2E1B),
    background = Color(0xFF1E1812),
    onBackground = Color(0xFFF0E4D0),
    surface = Color(0xFF27201A),
    onSurface = Color(0xFFF0E4D0),
    surfaceVariant = Color(0xFF3A2F25),
    onSurfaceVariant = Color(0xFFD9C8B0),
    outline = Color(0xFF9C8870),
    error = Color(0xFFF2B8B5),
)

/** Minimal Elegant mode: same palette, calmer surfaces and no gold accents. */
private val MinimalLight = lightColorScheme(
    primary = HeritageColors.InkBrown,
    onPrimary = Color.White,
    primaryContainer = HeritageColors.Ivory,
    onPrimaryContainer = HeritageColors.InkBrown,
    secondary = HeritageColors.EarthBrown,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE2CE),
    onSecondaryContainer = HeritageColors.InkBrown,
    tertiary = HeritageColors.MossGreen,
    onTertiary = Color.White,
    background = Color(0xFFFCF9F3),
    onBackground = HeritageColors.InkBrown,
    surface = Color.White,
    onSurface = HeritageColors.InkBrown,
    surfaceVariant = Color(0xFFF2ECE1),
    onSurfaceVariant = Color(0xFF5B4735),
    outline = Color(0xFFB8AA96),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 44.sp, lineHeight = 52.sp),
    displayMedium = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 42.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 13.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp),
)

/** Spacing tokens. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
}

@Composable
fun LichGiaDinhVietTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val colors = when {
        mode == ThemeMode.DARK || (mode == ThemeMode.HERITAGE && systemDark) -> HeritageDark
        mode == ThemeMode.MINIMAL -> MinimalLight
        else -> HeritageLight
    }
    MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
}
