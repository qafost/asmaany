package com.qafost.asmaany.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.R

/** وضع الثيم: تلقائي مع النظام، أو نهاري، أو ليلي. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * كل ألوان التطبيق في مكان واحد. الأكسنت واحد في الثيمين.
 * أي لون بيتقرا من هنا — مفيش ألوان متناثرة في الشاشات.
 */
data class Palette(
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentText: Color,
    val accentOn: Color,
    val accentSoft: Color,
    val softButton: Color,
    val isDark: Boolean,
)

val DarkPalette = Palette(
    background = Color(0xFF08080A),
    surface = Color(0xFF16161A),
    surfaceAlt = Color(0xFF1E1E23),
    textPrimary = Color(0xFFF6F6F3),
    textSecondary = Color(0xFF9C9CA4),
    textTertiary = Color(0xFF6E6E78),
    accent = Color(0xFF2F6BFF),
    accentText = Color(0xFF8FB2FF),
    accentOn = Color(0xFFFFFFFF),
    accentSoft = Color(0xFF1A2A50),
    softButton = Color(0x12FFFFFF),
    isDark = true,
)

val LightPalette = Palette(
    background = Color(0xFFF4F5F8),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFEBEDF2),
    textPrimary = Color(0xFF0D0F14),
    textSecondary = Color(0xFF525863),
    textTertiary = Color(0xFF5F6672),
    accent = Color(0xFF2F6BFF),
    accentText = Color(0xFF1F4CCB),
    accentOn = Color(0xFFFFFFFF),
    accentSoft = Color(0xFFE4EBFF),
    softButton = Color(0x0F0D0F14),
    isDark = false,
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }

val Ink: Color
    @Composable get() = LocalPalette.current.background

val Card: Color
    @Composable get() = LocalPalette.current.surface

val CardSoft: Color
    @Composable get() = LocalPalette.current.surfaceAlt

val TextPrimary: Color
    @Composable get() = LocalPalette.current.textPrimary

val TextSecondary: Color
    @Composable get() = LocalPalette.current.textSecondary

val TextTertiary: Color
    @Composable get() = LocalPalette.current.textTertiary

val Accent: Color
    @Composable get() = LocalPalette.current.accent

/** الأكسنت لما يتكتب كنص/أيقونة على خلفية أكسنت فاتحة — أغمق في النهاري وأفتح في الليلي. */
val AccentText: Color
    @Composable get() = LocalPalette.current.accentText

val AccentDim: Color
    @Composable get() = LocalPalette.current.accent

val AccentOn: Color
    @Composable get() = LocalPalette.current.accentOn

val AccentSoft: Color
    @Composable get() = LocalPalette.current.accentSoft

/** خلفية أزرار الأيقونات الخفيفة — فاتحة في الليلي، غامقة في النهاري. */
val SoftButton: Color
    @Composable get() = LocalPalette.current.softButton

/**
 * خط التطبيق: Rubik (اختاره المستخدم) بأوزانه الحقيقية من الملف المتغيّر،
 * وAlexandria كخط احتياطي لو أي حرف ناقص.
 */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Arabic = FontFamily(
    Font(R.font.rubik, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.rubik, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.rubik, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.rubik, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.alexandria, weight = FontWeight.Normal),
)

@Composable
private fun scheme(palette: Palette) = if (palette.isDark) {
    darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.accentOn,
        secondary = palette.accent,
        onSecondary = palette.accentOn,
        background = palette.background,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceAlt,
        onSurfaceVariant = palette.textSecondary,
    )
} else {
    lightColorScheme(
        primary = palette.accent,
        onPrimary = palette.accentOn,
        secondary = palette.accent,
        onSecondary = palette.accentOn,
        background = palette.background,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceAlt,
        onSurfaceVariant = palette.textSecondary,
    )
}

@Composable
private fun typography(palette: Palette) = Typography(
    displayLarge = TextStyle(fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 38.sp, color = palette.textPrimary),
    headlineMedium = TextStyle(fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 33.sp, color = palette.textPrimary),
    titleLarge = TextStyle(fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 26.sp, color = palette.textPrimary),
    titleMedium = TextStyle(fontFamily = Arabic, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp, color = palette.textPrimary),
    bodyMedium = TextStyle(fontFamily = Arabic, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 20.sp, color = palette.textSecondary),
    labelSmall = TextStyle(fontFamily = Arabic, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 16.sp, color = palette.textTertiary),
)

@Composable
fun AsmaanyTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    accent: Color? = null,
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val base = if (dark) DarkPalette else LightPalette
    val baseEd = if (dark) com.qafost.asmaany.ui.design.EdDark else com.qafost.asmaany.ui.design.EdLight
    // لون الأكسنت المختار: بنبني منه نسخة مقروءة للخلفية الحالية.
    val palette = if (accent == null) base else base.copy(
        accent = accent,
        accentText = if (dark) androidx.compose.ui.graphics.lerp(accent, Color.White, 0.35f)
        else androidx.compose.ui.graphics.lerp(accent, Color.Black, 0.22f),
        accentSoft = if (dark) androidx.compose.ui.graphics.lerp(accent, Color.Black, 0.72f)
        else androidx.compose.ui.graphics.lerp(accent, Color.White, 0.86f),
    )
    val ed = if (accent == null) baseEd else baseEd.copy(
        blue = accent,
        copper = accent,
        copperInk = if (dark) androidx.compose.ui.graphics.lerp(accent, Color.White, 0.35f)
        else androidx.compose.ui.graphics.lerp(accent, Color.Black, 0.22f),
    )
    val density = androidx.compose.ui.platform.LocalDensity.current
    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides
            androidx.compose.ui.unit.Density(density.density, fontScale),
    ) {
    CompositionLocalProvider(LocalPalette provides palette) {
        CompositionLocalProvider(com.qafost.asmaany.ui.design.LocalEd provides ed) {
            MaterialTheme(
                colorScheme = scheme(palette),
                typography = typography(palette),
                content = content,
            )
        }
    }
    }
}
