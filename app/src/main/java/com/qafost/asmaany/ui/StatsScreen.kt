package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide
import com.qafost.asmaany.data.ListenStats

@Composable
fun StatsScreen(stats: ListenStats, onBack: () -> Unit) {
    val plays = stats.totalPlays()
    val songs = stats.topSongs(20)
    val artists = stats.topArtists(8)

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(
                icon = Lucide.ArrowLeft,
                contentDescription = "رجوع",
                onClick = onBack,
                size = 40.dp,
                background = SoftButton,
            )
            Spacer(Modifier.width(12.dp))
            Text("إحصائياتي", style = MaterialTheme.typography.headlineMedium)
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatCard("مرة تشغيل", plays.toString(), Modifier.weight(1f))
            StatCard("دقيقة استماع", stats.totalMinutes().toString(), Modifier.weight(1f))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 22.dp, end = 22.dp, top = 12.dp, bottom = 40.dp,
            ),
        ) {
            if (artists.isNotEmpty()) {
                item { SectionHeader("أكتر فنانين سمعتهم", Modifier.padding(horizontal = 0.dp)) }
                items(artists) { (artist, count) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(artist, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("$count", style = MaterialTheme.typography.labelSmall, color = Accent)
                    }
                }
            }
            if (songs.isNotEmpty()) {
                item { SectionHeader("أكتر أغاني", Modifier.padding(horizontal = 0.dp)) }
                items(songs) { play ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                play.title.ifBlank { "بدون اسم" },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                            )
                            Text(play.artist, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        Text("${play.plays}", style = MaterialTheme.typography.labelSmall, color = Accent)
                    }
                }
            }
            if (plays == 0) {
                item {
                    Text(
                        "لسه مسجلتش استماع. شغّل أي أغنية وهتبدأ الأرقام تظهر هنا.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Card)
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
