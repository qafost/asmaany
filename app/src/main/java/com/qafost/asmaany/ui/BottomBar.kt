package com.qafost.asmaany.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.House
import com.composables.icons.lucide.Library
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Radio
import com.composables.icons.lucide.Search

private data class TabItem(val icon: ImageVector, val label: String)

private val tabs = listOf(
    TabItem(Lucide.House, "الرئيسية"),
    TabItem(Lucide.Library, "المكتبة"),
    TabItem(Lucide.Search, "دوّر"),
    TabItem(Lucide.Radio, "راديو"),
)

/**
 * الشريط السفلي: عائم من غير أي بانل، الأيقونة فوق والاسم تحتها،
 * وكل عنصر واخد نفس العرض الثابت عشان الأيقونات متتحركش لما تبدّل تاب.
 */
@Composable
fun TarabBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    backdrop: android.graphics.Bitmap? = null,
) {
    var bounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp)
            .onGloballyPositioned { bounds = it.boundsInWindow() },
    ) {
        val shot = backdrop
        val rect = bounds
        if (shot != null && rect != null) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(30.dp)),
            ) {
                drawIntoCanvas { canvas ->
                    val src = android.graphics.Rect(
                        rect.left.toInt(),
                        rect.top.toInt(),
                        rect.right.toInt(),
                        rect.bottom.toInt(),
                    )
                    val dst = android.graphics.Rect(0, 0, size.width.toInt(), size.height.toInt())
                    val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
                    canvas.nativeCanvas.drawBitmap(shot, src, dst, paint)
                }
            }
        }
        Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Card.copy(alpha = 0.40f))
            .border(
                width = 1.dp,
                color = if (LocalPalette.current.isDark) {
                    Color.White.copy(alpha = 0.13f)
                } else {
                    Color.Black.copy(alpha = 0.07f)
                },
                shape = RoundedCornerShape(30.dp),
            )
                .padding(horizontal = 6.dp, vertical = 14.dp)
                .height(80.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
        tabs.forEachIndexed { index, item ->
            val active = index == selected
            // في الوضع الداكن: المختار أبيض كامل والباقي أبيض باهت
            val dark = LocalPalette.current.isDark
            val activeTint = if (dark) Color.White else Accent
            val idleTint = if (dark) Color.White.copy(alpha = 0.58f) else TextSecondary
            val tint by animateColorAsState(
                if (active) activeTint else idleTint,
                tween(200),
                label = "tabTint",
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .clickable { onSelect(index) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (active) item.label else "",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = tint,
                    maxLines = 1,
                )
            }
        }
        }
    }
}
