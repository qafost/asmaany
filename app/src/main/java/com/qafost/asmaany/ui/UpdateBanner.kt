package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.UpdateInfo

/** كارت صغير بيقول إن فيه تحديث، ومش بيقفل الشغل. */
@Composable
fun UpdateBanner(
    info: UpdateInfo,
    progress: Float?,
    downloading: Boolean,
    onUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(AccentSoft)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (downloading) "بينزّل التحديث…" else "تحديث متاح · v" + info.version,
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentText,
                )
                Text(
                    text = if (downloading) ((progress ?: 0f) * 100).toInt().toString() + "%" else "دوس لتحديث التطبيق",
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentText,
                )
            }
            Spacer(Modifier.width(10.dp))
            if (!downloading) {
                Text(
                    text = "تحديث",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Accent)
                        .clickable(onClick = onUpdate)
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                )
            }
        }
        if (downloading) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (progress ?: 0f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = Accent,
            )
        }
    }
}
