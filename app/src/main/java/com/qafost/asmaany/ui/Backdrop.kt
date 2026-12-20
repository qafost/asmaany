package com.qafost.asmaany.ui

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.AsmaanyApp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * لونين طالعين من صورة الغلاف نفسها، عشان الخلفية الضبابية تبقى من ألوان الغلاف.
 */
@Composable
fun rememberArtColors(songId: Long?, fallbackSeed: String = ""): Pair<Color, Color> {
    val context = LocalContext.current
    val app = context.applicationContext as AsmaanyApp
    var colors by remember(songId) { mutableStateOf(fallbackColors(fallbackSeed)) }

    LaunchedEffect(songId) {
        if (songId == null) {
            colors = fallbackColors(fallbackSeed)
            return@LaunchedEffect
        }
        val bitmap = app.library.artworkById(songId)
        colors = if (bitmap != null) extractColors(bitmap) else fallbackColors(fallbackSeed)
    }
    return colors
}

private fun fallbackColors(seed: String): Pair<Color, Color> {
    val palettes = listOf(
        Color(0xFF2C3A18) to Color(0xFF141810),
        Color(0xFF33261A) to Color(0xFF17110D),
        Color(0xFF1B2E33) to Color(0xFF0E1416),
        Color(0xFF2A1E33) to Color(0xFF14101A),
        Color(0xFF33202A) to Color(0xFF171016),
    )
    return palettes[abs(seed.hashCode()) % palettes.size]
}

/** أبسط استخراج لونين: بنصغّر الصورة ونختار ألمع لون مشبع + متوسط عام. */
fun extractColors(bitmap: Bitmap): Pair<Color, Color> {
    val size = 24
    val small = Bitmap.createScaledBitmap(bitmap, size, size, false)
    var bestHueColor = 0
    var bestScore = -1f
    var rSum = 0L
    var gSum = 0L
    var bSum = 0L
    var count = 0

    for (y in 0 until small.height) {
        for (x in 0 until small.width) {
            val pixel = small.getPixel(x, y)
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            val maxC = max(r, max(g, b)).toFloat()
            val minC = min(r, min(g, b)).toFloat()
            val saturation = if (maxC <= 0f) 0f else (maxC - minC) / maxC
            val brightness = maxC / 255f
            val score = saturation * 0.75f + brightness * 0.25f
            if (score > bestScore) {
                bestScore = score
                bestHueColor = pixel
            }
            rSum += r
            gSum += g
            bSum += b
            count++
        }
    }
    small.recycle()

    if (count == 0) return Color(0xFF22282A) to Color(0xFF101214)

    val avg = Color(
        (rSum / count).toInt().coerceIn(0, 255),
        (gSum / count).toInt().coerceIn(0, 255),
        (bSum / count).toInt().coerceIn(0, 255),
    )
    val vivid = Color(bestHueColor)
    return soften(vivid) to soften(avg)
}

private fun soften(color: Color): Color = Color(
    red = color.red * 0.75f + 0.10f,
    green = color.green * 0.75f + 0.10f,
    blue = color.blue * 0.75f + 0.10f,
)

/**
 * خلفية الشاشة: أسود عميق + بقعتين ضبابيتين من ألوان الغلاف.
 */
@Composable
fun GradientBackdrop(
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = LocalPalette.current.isDark
    // في الثيم النهاري بنغسل ألوان الغلاف ناحية الأبيض بدل ما تطلع موحلة
    val primaryWashed = if (isDark) primary else lerp(primary, Color.White, 0.82f)
    val secondaryWashed = if (isDark) secondary else lerp(secondary, Color.White, 0.88f)
    val animatedPrimary by animateColorAsState(primaryWashed, tween(700), label = "backdropPrimary")
    val animatedSecondary by animateColorAsState(secondaryWashed, tween(700), label = "backdropSecondary")
    val configuration = LocalConfiguration.current
    val widthDp = configuration.screenWidthDp.dp

    Box(modifier = modifier.fillMaxSize().background(Ink)) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(animatedPrimary.copy(alpha = if (isDark) 0.55f else 0.85f), Color.Transparent),
                        center = Offset(x = 0f, y = 0f),
                        radius = widthDp.value * 3.4f,
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(animatedSecondary.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(x = widthDp.value * 2.6f, y = widthDp.value * 1.9f),
                        radius = widthDp.value * 3.6f,
                    ),
                ),
        )
        content()
    }
}
