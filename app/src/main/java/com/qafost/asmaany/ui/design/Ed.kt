package com.qafost.asmaany.ui.design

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.ui.Arabic
import com.qafost.asmaany.ui.ThemeMode

/**
 * نظام تصميم «أسمعني» التحريري — مبني من الصفر.
 *
 * الفكرة: مفيش كروت ومفيش ظلال. المحتوى قاعد على السطح مباشرة،
 * والفصل بين الأقسام بخط رفيع 1dp. أكسنت واحد نحاسي، تايبوغرافي كبير،
 * والقوايم نصّية طويلة بدل الشبكات.
 */
data class EdColors(
    val bg: Color,
    /** تدرّج خلفية الشاشة — أزرق الهوية، مش لون الغلاف. */
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val ink: Color,
    val inkDim: Color,
    val inkFaint: Color,
    /** نحاسي للتعبئة والعناصر الكبيرة. */
    val copper: Color,
    /** نحاسي مقروء للنصوص الصغيرة — مضمون فوق 4.5:1 في الثيمين. */
    val copperInk: Color,
    /** أزرق الهوية — اللون الأساسي للأزرار والحالات المميزة. */
    val blue: Color,
    val blueOn: Color,
    /** تعبئة شريط التقدم وسكته. */
    val progressFill: Color,
    val progressTrack: Color,
    val rule: Color,
    val ruleStrong: Color,
    val track: Color,
    val pill: Color,
    val pillBorder: Color,
    /** طبقة فوق البلور (أبيض ٨٪ في الليل). */
    val pillTint: Color,
    /** لو البلور مش متاح: خلفية معتّمة صلبة — المحتوى ما يبانش من وراها. */
    val pillSolid: Color,
    /** خلفية شريط الأغنية الصغير فوق الشريط السفلي — صلبة. */
    val miniBar: Color,
    val isDark: Boolean,
)

/** ليلي: أسود عميق + كريمي. النحاسي #C9A227 = 8.18:1 على الأسود. */
val EdDark = EdColors(
    bg = Color(0xFF000000),
    bgTop = Color(0xFF000000),
    bgMid = Color(0xFF000000),
    bgBottom = Color(0xFF000000),
    ink = Color(0xFFF5F3EE),
    inkDim = Color(0x73F5F3EE),
    inkFaint = Color(0x59F5F3EE),
    copper = Color(0xFF2F6BFF),
    copperInk = Color(0xFF5B8CFF),
    blue = Color(0xFF2F6BFF),
    blueOn = Color(0xFFFFFFFF),
    progressFill = Color(0xFFFFFFFF),
    progressTrack = Color(0x1FFFFFFF),
    rule = Color(0x12FFFFFF),
    ruleStrong = Color(0x24FFFFFF),
    track = Color(0x1FFFFFFF),
    pill = Color(0xFF000000),
    pillBorder = Color(0x2BFFFFFF),
    pillTint = Color(0x00000000),
    pillSolid = Color(0xFF000000),
    miniBar = Color(0xFF141414),
    isDark = true,
)

/** نهاري: عاجي + حبر. النحاسي للنص #8A6410 = 5.14:1 على العاجي. */
val EdLight = EdColors(
    bg = Color(0xFFFBFAF7),
    bgTop = Color(0xFFE9EEFB),
    bgMid = Color(0xFFF4F6FA),
    bgBottom = Color(0xFFFBFAF7),
    ink = Color(0xFF141414),
    inkDim = Color(0x8A141414),
    inkFaint = Color(0x66141414),
    copper = Color(0xFF2F6BFF),
    copperInk = Color(0xFF1D4ED8),
    blue = Color(0xFF2F6BFF),
    blueOn = Color(0xFFFFFFFF),
    progressFill = Color(0xFF141414),
    progressTrack = Color(0x14000000),
    rule = Color(0x14000000),
    ruleStrong = Color(0x1F000000),
    track = Color(0x1A000000),
    pill = Color(0xFFFFFFFF),
    pillBorder = Color(0x1A000000),
    pillTint = Color(0x00000000),
    pillSolid = Color(0xFFFFFFFF),
    miniBar = Color(0xFFF1F1EF),
    isDark = false,
)

val LocalEd = staticCompositionLocalOf { EdDark }

/** مسافات موحّدة: 24 حرف الشاشة، 16 بين العناصر، 12 جوه الكتل. */
object EdSpace {
    val screenX = 20.dp
    /** بين قسم وقسم. */
    val section = 32.dp
    /** بين عنوان القسم ومحتواه. */
    val item = 12.dp
    val tight = 10.dp
    val pillHeight = 68.dp
    val pillSide = 16.dp
    val pillBottom = 12.dp
}

/**
 * التايبوغرافي: Rubik بأوزانه الحقيقية. الأرقام tabular عشان المدد
 * متترعشش وهي بتتغير.
 */
object EdType {
    val display = TextStyle(
        fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 42.sp,
        lineHeight = 52.sp, letterSpacing = (-1.2).sp,
    )
    val h1 = TextStyle(
        fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 30.sp,
        lineHeight = 38.sp, letterSpacing = (-0.6).sp,
    )
    val h2 = TextStyle(
        fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 22.sp,
        lineHeight = 30.sp, letterSpacing = (-0.4).sp,
    )
    val h3 = TextStyle(
        fontFamily = Arabic, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
        lineHeight = 26.sp,
    )
    val title = TextStyle(
        fontFamily = Arabic, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
        lineHeight = 22.sp,
    )
    val body = TextStyle(
        fontFamily = Arabic, fontWeight = FontWeight.Normal, fontSize = 13.sp,
        lineHeight = 20.sp,
    )
    val meta = TextStyle(
        fontFamily = Arabic, fontWeight = FontWeight.Medium, fontSize = 11.sp,
        lineHeight = 16.sp,
    )
    val caps = TextStyle(
        fontFamily = Arabic, fontWeight = FontWeight.SemiBold, fontSize = 10.sp,
        lineHeight = 14.sp, letterSpacing = 1.6.sp,
    )
    /** أرقام بخط أحادي المسافة عشان المدد تفضل مصطفّة. */
    val time = meta.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, letterSpacing = 0.sp)
}

@Composable
fun EdTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val ed = if (dark) EdDark else EdLight
    val scheme = if (dark) {
        darkColorScheme(
            primary = ed.copper, onPrimary = ed.bg, secondary = ed.copper,
            onSecondary = ed.bg, background = ed.bg, onBackground = ed.ink,
            surface = ed.bg, onSurface = ed.ink, surfaceVariant = ed.bg, onSurfaceVariant = ed.inkDim,
        )
    } else {
        lightColorScheme(
            primary = ed.copperInk, onPrimary = Color.White, secondary = ed.copperInk,
            onSecondary = Color.White, background = ed.bg, onBackground = ed.ink,
            surface = ed.bg, onSurface = ed.ink, surfaceVariant = ed.bg, onSurfaceVariant = ed.inkDim,
        )
    }
    val typography = Typography(
        displayLarge = EdType.display.copy(color = ed.ink),
        headlineMedium = EdType.h1.copy(color = ed.ink),
        titleLarge = EdType.h2.copy(color = ed.ink),
        titleMedium = EdType.title.copy(color = ed.ink),
        bodyMedium = EdType.body.copy(color = ed.inkDim),
        labelSmall = EdType.meta.copy(color = ed.inkFaint),
    )
    CompositionLocalProvider(LocalEd provides ed) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
