package com.qafost.asmaany.ui.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * مناخ الشاشة: تدرّج من لون الغلاف الشغال ناحية خلفية الثيم.
 * في الليلي بنخفّف اللون جداً (روح داكنة مش مسطحة)، وفي النهاري
 * بنغسله ناحية العاجي فالصفحة تبقى دافية.
 */
@Composable
fun EdMood(
    artColors: Pair<Color, Color>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val ed = LocalEd.current
    // مناخ الصفحة بيتولد من لون غلاف الأغنية الشغالة.
    val top = if (ed.isDark) lerp(artColors.first, ed.bg, 0.74f) else lerp(artColors.first, ed.bg, 0.88f)
    val mid = if (ed.isDark) lerp(artColors.first, ed.bg, 0.90f) else lerp(artColors.first, ed.bg, 0.95f)
    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to top,
                    0.42f to mid,
                    1f to ed.bg,
                ),
            ),
    ) {
        // لمعة خفيفة في أعلى الشاشة تدي إحساس عمق بدل لون مسطح
        Box(
            Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            (if (ed.isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.55f)),
                            Color.Transparent,
                        ),
                        radius = 620f,
                    ),
                ),
        )
        content()
    }
}

/** اسم «أسمعني» + الخط الذهبي الرفيع تحته — عنصر العلامة. */
@Composable
fun EdWordmark(modifier: Modifier = Modifier, size: Int = 26) {
    val ed = LocalEd.current
    Column(modifier) {
        Text(
            text = "اسمَعْني",
            style = EdType.h1.copy(fontSize = size.sp, lineHeight = (size + 6).sp, letterSpacing = (-0.6).sp),
            color = ed.ink,
        )
        Box(
            Modifier
                .padding(top = 7.dp)
                .size(width = 40.dp, height = 2.dp)
                .background(ed.copper),
        )
    }
}

/** شارة «قيد التشغيل» بنقطة نحاسية بتنبلج. */
@Composable
fun EdNowBadge(label: String = "قيد التشغيل", modifier: Modifier = Modifier) {
    val ed = LocalEd.current
    val pulse = rememberInfiniteTransition(label = "badge")
    val glow by pulse.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow",
    )
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(ed.copper.copy(alpha = glow)),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(5.dp).clip(CircleShape).background(ed.copperInk))
        }
        Text(
            text = label,
            style = EdType.caps,
            color = ed.copperInk,
            modifier = Modifier.padding(start = 7.dp),
        )
    }
}

/**
 * موجة صوت رفيعة. بتتحرك بلطف لو الأغنية شغالة، وثابتة لو واقفة.
 * مش تمثيل حقيقي للصوت — دي تفصيلة بصرية فقط.
 */
@Composable
fun EdWaveform(
    modifier: Modifier = Modifier,
    color: Color? = null,
    bars: Int = 42,
    playing: Boolean = true,
) {
    val ed = LocalEd.current
    val tint = color ?: ed.copper
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
    val shift = if (playing) phase else 0f
    Canvas(modifier.fillMaxWidth().height(34.dp)) {
        val gap = 3.dp.toPx()
        val barW = 2.dp.toPx()
        val total = bars * barW + (bars - 1) * gap
        val startX = size.width - total
        for (i in 0 until bars) {
            val v = 0.22f + 0.78f * abs(sin(i * 0.7f + shift) * cos(i * 0.23f + shift * 0.5f))
            val h = (v * size.height).coerceAtLeast(2.dp.toPx())
            val edge = 1f - abs(i - bars / 2f) / (bars / 2f)
            val alpha = 0.35f + 0.65f * edge
            drawRoundRect(
                color = tint.copy(alpha = alpha),
                topLeft = Offset(startX + i * (barW + gap), (size.height - h) / 2f),
                size = Size(barW, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
            )
        }
    }
}

private val artistPalette = listOf(
    Color(0xFF3B2E1E), Color(0xFF2C3A2A), Color(0xFF33263B),
    Color(0xFF3B2A22), Color(0xFF22323B), Color(0xFF3B3322),
)

/**
 * فنان كدايرة بلون مشتق من اسمه + أول حرف. مفيش صور فنانين في
 * مكتبة التليفون، فالحرف هو الصورة.
 */
@Composable
fun EdArtistCircle(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    showName: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val ed = LocalEd.current
    val base = artistPalette[abs(name.hashCode()) % artistPalette.size]
    val fill = if (ed.isDark) lerp(base, ed.bg, 0.18f) else lerp(base, ed.bg, 0.52f)
    val letterColor = if (ed.isDark) Color(0xFFF3EFE6) else lerp(base, Color.Black, 0.15f)
    Column(
        modifier = (if (onClick != null) modifier.clickable(onClick = onClick) else modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(fill),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name.trim().take(1),
                style = EdType.h2.copy(fontSize = (size.value * 0.34f).sp),
                color = letterColor,
                textAlign = TextAlign.Center,
            )
        }
        if (showName) {
            Text(
                text = name,
                style = EdType.meta,
                color = ed.inkDim,
                maxLines = 1,
            )
        }
    }
}
