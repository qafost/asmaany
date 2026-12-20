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

val Ink = Color(0xFF08080B)
val InkTop = Color(0xFF101017)
val Card = Color(0xFF17171F)
val CardSoft = Color(0xFF20202A)
val Accent = Color(0xFFE9A93C)
val AccentSoft = Color(0xFFF3C979)
val TextPrimary = Color(0xFFF6F4EF)
val TextSecondary = Color(0xFFA8A5B3)
val TextTertiary = Color(0xFF6E6C7A)

val Arabic = FontFamily(Font(R.font.alexandria))

private val AsmaanyColors = darkColorScheme(
    primary = Accent,
    onPrimary = Ink,
    secondary = AccentSoft,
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
        fontSize = 32.sp,
        lineHeight = 40.sp,
        color = TextPrimary,
    ),
    headlineMedium = TextStyle(
        fontFamily = Arabic,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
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
