package com.qafost.asmaany.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.R

/** خلفية عميقة، وفصل بالمسافة والدرجة اللونية بس — مفيش بوردر ولا ظل. */
val Ink = Color(0xFF08080A)
val InkSoft = Color(0xFF101013)
val Card = Color(0xFF16161A)
val CardSoft = Color(0xFF1E1E23)

/**
 * لون التطبيق الرئيسي — مكان واحد بس.
 * لو اتغير، كل الشاشات بتتغير معاه (الزرار الكبير، الشيبس، القلب، الشريط السفلي، شريط التقدم).
 */
val Accent = Color(0xFF2F6BFF)
val AccentDim = Color(0xFF1F4FC4)

val TextPrimary = Color(0xFFF6F6F3)
val TextSecondary = Color(0xFF9C9CA4)
val TextTertiary = Color(0xFF66666E)

val Arabic = FontFamily(Font(R.font.alexandria))

private val AsmaanyColors = darkColorScheme(
    primary = Accent,
    onPrimary = Ink,
    secondary = AccentDim,
    onSecondary = Ink,
    background = Ink,
    onBackground = TextPrimary,
    surface = Card,
    onSurface = TextPrimary,
    surfaceVariant = CardSoft,
    onSurfaceVariant = TextSecondary,
)

private val AsmaanyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Arabic,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        color = TextPrimary,
    ),
    headlineMedium = TextStyle(
        fontFamily = Arabic,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 33.sp,
        color = TextPrimary,
    ),
    titleLarge = TextStyle(
        fontFamily = Arabic,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        color = TextPrimary,
    ),
    titleMedium = TextStyle(
        fontFamily = Arabic,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = TextPrimary,
    ),
    bodyMedium = TextStyle(
        fontFamily = Arabic,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        color = TextSecondary,
    ),
    labelSmall = TextStyle(
        fontFamily = Arabic,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = TextTertiary,
    ),
)

@Composable
fun AsmaanyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AsmaanyColors,
        typography = AsmaanyTypography,
        content = content,
    )
}
