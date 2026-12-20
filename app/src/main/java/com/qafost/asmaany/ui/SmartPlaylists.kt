package com.qafost.asmaany.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Folder
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Sparkles
import com.qafost.asmaany.data.ListenStats
import com.qafost.asmaany.data.Song

/** قايمة ذكية بتتولد من مكتبته هو، مش قايمة بيعملها بإيده. */
data class SmartPlaylist(val title: String, val subtitle: String, val icon: ImageVector, val songs: List<Song>)

fun smartPlaylists(songs: List<Song>, stats: ListenStats): List<SmartPlaylist> {
    val byId = songs.associateBy { it.id }
    val mostPlayed = stats.topSongs(50).mapNotNull { byId[it.songId] }
    val recent = songs.sortedByDescending { it.dateAdded }.take(50)
    val byFolder = songs
        .filter { it.folder.isNotBlank() }
        .groupBy { it.folder }
        .maxByOrNull { it.value.size }
        ?.let { it.key to it.value } 

    return buildList {
        if (mostPlayed.isNotEmpty()) {
            add(SmartPlaylist("أكتر ما سمعت", "${mostPlayed.size} أغنية من إحصائياتك", Lucide.Sparkles, mostPlayed))
        }
        if (recent.isNotEmpty()) {
            add(SmartPlaylist("أحدث ما ضفت", "${recent.size} أغنية", Lucide.Clock, recent))
        }
        if (byFolder != null) {
            add(SmartPlaylist("من فولدر ${byFolder.first}", "${byFolder.second.size} أغنية", Lucide.Folder, byFolder.second))
        }
    }
}

@Composable
fun SmartPlaylistSection(
    playlists: List<SmartPlaylist>,
    onOpen: (SmartPlaylist) -> Unit,
) {
    if (playlists.isEmpty()) return
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Text(
            "قوايم ذكية",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 10.dp),
        )
        playlists.forEach { playlist ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Card)
                    .clickable { onOpen(playlist) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                Row(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(AccentSoft),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = playlist.icon,
                        contentDescription = null,
                        tint = AccentText,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(playlist.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(playlist.subtitle, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
    }
}
