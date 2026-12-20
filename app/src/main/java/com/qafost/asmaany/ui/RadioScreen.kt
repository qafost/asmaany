package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.data.RadioStation
import com.qafost.asmaany.player.NowPlayingState

@Composable
fun RadioScreen(
    stations: List<RadioStation>,
    nowPlaying: NowPlayingState,
    onPlayStation: (RadioStation) -> Unit,
    onToggle: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(horizontal = 22.dp, vertical = 14.dp)) {
                Text("الراديو", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text("بث مباشر من مصر — بيشتغل على النت", style = MaterialTheme.typography.bodyMedium)
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .height(132.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Card)
                    .padding(20.dp),
            ) {
                Column(Modifier.align(Alignment.CenterStart)) {
                    Text("على الهوا", style = MaterialTheme.typography.labelSmall, color = Accent)
                    Spacer(Modifier.height(6.dp))
                    Text("راديو مصري طول اليوم", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text("اختر محطة ودوس تشغيل.", style = MaterialTheme.typography.bodyMedium)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Radio, contentDescription = null, tint = Accent, modifier = Modifier.size(24.dp))
                }
            }
        }

        item { SectionHeader("محطات", Modifier.padding(top = 18.dp)) }

        items(stations, key = { it.id }) { station ->
            val isThis = nowPlaying.isRadio && nowPlaying.title == station.name
            MediaRow(
                songId = null,
                title = station.name,
                subtitle = station.tagline,
                onClick = { if (isThis) onToggle() else onPlayStation(station) },
                onPlay = { if (isThis) onToggle() else onPlayStation(station) },
                isCurrent = isThis,
                isPlaying = nowPlaying.isPlaying,
                seed = station.name,
            )
        }
    }
}
