package com.qafost.asmaany.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.background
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
import dev.chrisbanes.haze.hazeChild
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
fun TarabBottomBar(selected: Int, onSelect: (Int) -> Unit, hazeState: dev.chrisbanes.haze.HazeState? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(30.dp))
            .then(
                if (hazeState != null) {
                    Modifier.hazeChild(
                        state = hazeState,
                        style = dev.chrisbanes.haze.HazeStyle(blurRadius = 4.dp),
                        shape = RoundedCornerShape(30.dp),
                    )
                } else {
                    Modifier
                },
            )
            .background(Card.copy(alpha = 0.30f))
            .border(
                width = 1.dp,
                color = if (LocalPalette.current.isDark) {
                    Color.White.copy(alpha = 0.13f)
                } else {
                    Color.Black.copy(alpha = 0.07f)
                },
                shape = RoundedCornerShape(30.dp),
            )
            .padding(horizontal = 6.dp, vertical = 12.dp)
            .height(72.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, item ->
            val active = index == selected
            val tint by animateColorAsState(
                if (active) Accent else TextSecondary,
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
