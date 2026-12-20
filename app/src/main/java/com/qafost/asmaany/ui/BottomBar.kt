package com.qafost.asmaany.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
 * الشريط السفلي العائم: منفصل عن حواف الشاشة، مدوّر بالكامل، من غير ظل،
 * والعنصر المختار بيكبر ويبقى pill بلون الأكسنت الخفيف وفيه اسمه.
 */
@Composable
fun TarabBottomBar(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 26.dp)
            .padding(bottom = 10.dp)
            .clip(CircleShape)
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color.Transparent, Ink.copy(alpha = 0.20f)),
                ),
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, item ->
            val active = index == selected
            val glow by animateColorAsState(
                if (active) Accent.copy(alpha = 0.16f) else Color.Transparent,
                tween(220),
                label = "tabGlow",
            )
            val tint by animateColorAsState(
                if (active) AccentText else TextSecondary,
                tween(220),
                label = "tabTint",
            )
            val itemHeight by animateDpAsState(if (active) 44.dp else 40.dp, tween(220), label = "tabHeight")

            Row(
                modifier = Modifier
                    .height(itemHeight)
                    .clip(CircleShape)
                    .background(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            listOf(glow, Color.Transparent),
                        ),
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = if (active) 12.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = tint,
                    modifier = Modifier.size(21.dp),
                )
                if (active) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 10.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        ),
                        color = tint,
                    )
                }
            }
        }
    }
}
