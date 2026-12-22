package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.AsmaanyApp
import com.qafost.asmaany.data.HiddenSongs
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.ui.design.EdEmpty
import com.qafost.asmaany.ui.design.EdPage
import com.qafost.asmaany.ui.design.EdSpace
import com.qafost.asmaany.ui.design.EdTrackRow
import com.qafost.asmaany.ui.design.EdType
import com.qafost.asmaany.ui.design.LocalEd

/**
 * الأغاني المخفية: كل اللي اتخبّى من المكتبة، وكل واحد جنبه زرار يرجّعه.
 * الإخفاء بيسيب الملف على التليفون، فالرجوع مش محتاج أي حاجة غير إننا نفكّ العلامة.
 */
@Composable
fun HiddenSongsPage(
    onBack: () -> Unit,
    onRestored: () -> Unit,
) {
    val ed = LocalEd.current
    val context = LocalContext.current
    val app = context.applicationContext as AsmaanyApp
    var hidden by remember { mutableStateOf<List<Song>>(emptyList()) }
    var reload by remember { mutableStateOf(0) }

    LaunchedEffect(reload) {
        val ids = HiddenSongs.ids(context)
        hidden = if (ids.isEmpty()) {
            emptyList()
        } else {
            app.library.loadSongs(includeHidden = true).filter { it.id in ids }
        }
    }

    EdPage(title = "الأغاني المخفية", onBack = onBack) {
        if (hidden.isEmpty()) {
            EdEmpty(
                title = "مفيش أغاني مخفية",
                hint = "أي أغنية تخبّيها من المكتبة هتلاقيها هنا وترجّعها في أي وقت.",
                modifier = Modifier.padding(horizontal = EdSpace.screenX),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 172.dp),
            ) {
                items(hidden, key = { it.id }) { song ->
                    Row(
                        Modifier.padding(horizontal = EdSpace.screenX),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            EdTrackRow(
                                index = null,
                                title = song.displayTitle,
                                subtitle = song.displayArtist.ifBlank { song.displayAlbum },
                                durationMs = song.durationMs,
                                coverSongId = song.id,
                                onClick = { },
                            )
                        }
                        Text(
                            text = "رجّعها",
                            style = EdType.meta,
                            color = ed.copperInk,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(ed.blue.copy(alpha = 0.14f))
                                .clickable {
                                    HiddenSongs.unhide(context, song.id)
                                    reload++
                                    onRestored()
                                }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                }
            }
        }
    }
}
