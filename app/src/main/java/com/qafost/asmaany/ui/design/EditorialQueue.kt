package com.qafost.asmaany.ui.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.player.QueueEntry

/**
 * صفحة قائمة الانتظار: كل اللي في المشغّل بالترتيب، الحالية معلّمة
 * بالأزرق، والضغط على أي سطر بينطّ عليه ويشغّله.
 */
@Composable
fun QueuePage(
    entries: List<QueueEntry>,
    onBack: () -> Unit,
    onPick: (Int) -> Unit,
) {
    val ed = LocalEd.current
    EdPage(title = "قائمة الانتظار", onBack = onBack) {
        if (entries.isEmpty()) {
            EdEmpty(
                title = "القايمة فاضية",
                hint = "شغّل أغنية أو ألبوم وهتلاقي اللي جاي هنا.",
                modifier = Modifier.padding(horizontal = EdSpace.screenX, vertical = 24.dp),
            )
            return@EdPage
        }

        Column(Modifier.fillMaxSize()) {
            Text(
                text = "${entries.size} أغنية في القايمة",
                style = EdType.caps,
                color = ed.inkFaint,
                modifier = Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 14.dp, bottom = 6.dp),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = EdSpace.screenX, vertical = 4.dp),
                verticalArrangement = Arrangement.Top,
            ) {
                items(entries, key = { it.index }) { entry ->
                    EdTrackRow(
                        index = entry.index + 1,
                        title = entry.title.ifBlank { "بدون اسم" },
                        subtitle = entry.subtitle,
                        durationMs = 0L,
                        playing = entry.isCurrent,
                        coverSongId = entry.songId,
                        onClick = { onPick(entry.index) },
                    )
                }
            }
        }
    }
}
