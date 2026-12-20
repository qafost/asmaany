package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
            Column(Modifier.statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text("الراديو", style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.height(2.dp))
                Text(
                    "بث مباشر من مصر — بيشتغل على النت",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(140.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF2A2010), Color(0xFF151016))),
                    )
                    .padding(20.dp),
            ) {
                Column(Modifier.align(Alignment.CenterStart)) {
                    Text(
                        "على الهوا",
                        style = MaterialTheme.typography.labelSmall,
                        color = Accent,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "راديو مصري طول اليوم",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "اختر محطة ودوس تشغيل.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Box(Modifier.align(Alignment.CenterEnd)) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Radio, contentDescription = null, tint = Accent, modifier = Modifier.size(26.dp))
                    }
                }
            }
        }

        item { SectionHeader("محطات", Modifier.padding(top = 16.dp)) }

        items(stations, key = { it.id }) { station ->
            val isThis = nowPlaying.isRadio && nowPlaying.title == station.name
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { if (isThis) onToggle() else onPlayStation(station) }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isThis) Accent.copy(alpha = 0.18f) else Card),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Radio,
                        contentDescription = null,
                        tint = if (isThis) Accent else TextSecondary,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.size(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        station.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isThis) Accent else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        station.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                RoundIconButton(
                    icon = if (isThis && nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "تشغيل المحطة",
                    onClick = { if (isThis) onToggle() else onPlayStation(station) },
                    size = 40.dp,
                    background = if (isThis) Accent else Color.White.copy(alpha = 0.06f),
                    tint = if (isThis) Ink else TextPrimary,
                    iconSize = 20.dp,
                )
            }
        }
    }
}
