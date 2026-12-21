package com.qafost.asmaany.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.ListenStats
import com.qafost.asmaany.ui.design.EdEmpty
import com.qafost.asmaany.ui.design.EdPage
import com.qafost.asmaany.ui.design.EdRule
import com.qafost.asmaany.ui.design.EdSection
import com.qafost.asmaany.ui.design.EdSpace
import com.qafost.asmaany.ui.design.EdType
import com.qafost.asmaany.ui.design.LocalEd

/** صفحة الإحصائيات: رقمين كبيرين فوق، وبعدهم أكتر الفنانين والأغاني. */
@Composable
fun StatsScreen(stats: ListenStats, onBack: () -> Unit) {
    val ed = LocalEd.current
    val plays = stats.totalPlays()
    val songs = stats.topSongs(20)
    val artists = stats.topArtists(8)

    EdPage(title = "إحصائياتي", onBack = onBack) {
        if (plays == 0) {
            EdEmpty(
                title = "لسه مسجلتش استماع",
                hint = "شغّل أي أغنية وهتبدأ الأرقام تظهر هنا.",
                modifier = Modifier.padding(horizontal = EdSpace.screenX),
            )
            return@EdPage
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EdSpace.screenX, vertical = 18.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(plays.toString(), style = EdType.h1, color = ed.ink)
                Text("مرة تشغيل", style = EdType.caps, color = ed.inkFaint, modifier = Modifier.padding(top = 4.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(stats.totalMinutes().toString(), style = EdType.h1, color = ed.ink)
                Text("دقيقة استماع", style = EdType.caps, color = ed.inkFaint, modifier = Modifier.padding(top = 4.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 172.dp),
        ) {
            if (artists.isNotEmpty()) {
                item {
                    EdSection("أكتر فنانين سمعتهم", Modifier.padding(horizontal = EdSpace.screenX))
                }
                items(artists) { (artist, count) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = EdSpace.screenX, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(artist, style = EdType.title, color = ed.ink, modifier = Modifier.weight(1f))
                        Text("$count", style = EdType.time, color = ed.copperInk)
                    }
                    EdRule()
                }
            }
            if (songs.isNotEmpty()) {
                item {
                    EdSection("أكتر أغاني", Modifier.padding(horizontal = EdSpace.screenX))
                }
                items(songs) { play ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = EdSpace.screenX, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                play.title.ifBlank { "بدون اسم" },
                                style = EdType.title,
                                color = ed.ink,
                                maxLines = 1,
                            )
                            Text(play.artist, style = EdType.meta, color = ed.inkDim, maxLines = 1)
                        }
                        Text("${play.plays}", style = EdType.time, color = ed.copperInk)
                    }
                    EdRule()
                }
            }
        }
    }
}
