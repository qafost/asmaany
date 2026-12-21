package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.DuplicateGroup
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.ui.design.EdCaps
import com.qafost.asmaany.ui.design.EdEmpty
import com.qafost.asmaany.ui.design.EdPage
import com.qafost.asmaany.ui.design.EdRule
import com.qafost.asmaany.ui.design.EdSpace
import com.qafost.asmaany.ui.design.EdType
import com.qafost.asmaany.ui.design.LocalEd

/** صفحة الأغاني المكررة: كل مجموعة على حدة، وتحتها زر يحذف الزيادة. */
@Composable
fun DuplicatesScreen(
    groups: List<DuplicateGroup>,
    onDelete: (List<Song>) -> Unit,
    onBack: () -> Unit,
) {
    val ed = LocalEd.current

    EdPage(title = "الأغاني المكررة", onBack = onBack) {
        if (groups.isEmpty()) {
            EdEmpty(
                title = "مفيش أغاني مكررة",
                hint = "مكتبتك نضيفة — مفيش نسخ زيادة.",
                modifier = Modifier.padding(horizontal = EdSpace.screenX),
            )
            return@EdPage
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 172.dp),
        ) {
            items(groups) { group ->
                Column(Modifier.padding(horizontal = EdSpace.screenX)) {
                    Text(
                        text = group.title,
                        style = EdType.title,
                        color = ed.ink,
                        maxLines = 1,
                        modifier = Modifier.padding(top = 14.dp),
                    )
                    EdCaps(
                        group.artist + " · " + group.songs.size + " نسخة",
                        Modifier.padding(top = 4.dp, bottom = 8.dp),
                    )
                    group.songs.forEach { song ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(song.displayTitle, style = EdType.body, color = ed.ink, maxLines = 1)
                            Text(
                                song.folder + " · " + formatDuration(song.durationMs),
                                style = EdType.meta,
                                color = ed.inkDim,
                                maxLines = 1,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .padding(top = 10.dp, bottom = 6.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(ed.blue)
                            .clickable { onDelete(group.songs.drop(1)) }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text("احذف الزيادة", style = EdType.title, color = ed.blueOn)
                    }
                }
                EdRule()
            }
        }
    }
}
