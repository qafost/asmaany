package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.qafost.asmaany.data.DuplicateGroup
import com.qafost.asmaany.data.Song

@Composable
fun DuplicatesScreen(
    groups: List<DuplicateGroup>,
    onDelete: (List<Song>) -> Unit,
    onBack: () -> Unit,
) {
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
            Text("الأغاني المكررة", style = MaterialTheme.typography.headlineMedium)
        }

        if (groups.isEmpty()) {
            Text(
                "مفيش أغاني مكررة في مكتبتك.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(22.dp),
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 40.dp),
        ) {
            items(groups) { group ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Card)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(group.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        group.artist + " · " + group.songs.size + " نسخة",
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    group.songs.forEach { song ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(song.displayTitle, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                            Text(
                                song.folder + " · " + formatDuration(song.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "احذف الزيادة",
                        style = MaterialTheme.typography.titleMedium,
                        color = AccentText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AccentSoft)
                            .clickable { onDelete(group.songs.drop(1)) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
