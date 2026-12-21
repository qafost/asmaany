package com.qafost.asmaany.ui.design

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Playlist
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState
import com.qafost.asmaany.ui.formatSongCount

/**
 * صفحة مجموعة (ألبوم / فنان / فولدر / قايمة): رجوع + عنوان فوق،
 * كتلة غلاف ومعلومات، وبعدها قايمة الأغاني. نفس هيكل كل الصفحات.
 */
@Composable
fun EdCollectionPage(
    title: String,
    subtitle: String,
    artSongId: Long?,
    seed: String,
    songs: List<Song>,
    nowPlaying: NowPlayingState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlaySong: (Song) -> Unit,
    roundArt: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    emptyTitle: String = "مفيش أغاني هنا",
    emptyHint: String = "المجموعة دي فاضية دلوقتي.",
    rowAction: (@Composable (Song) -> Unit)? = null,
) {
    val ed = LocalEd.current
    EdPage(title = title, onBack = onBack, trailing = trailing) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = EdSpace.screenX, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (roundArt) {
                Box(Modifier.size(120.dp).clip(CircleShape)) {
                    EdCover(songId = artSongId, seed = seed, modifier = Modifier.fillMaxSize(), iconSize = 30.dp)
                }
            } else {
                EdCover(songId = artSongId, seed = seed, modifier = Modifier.size(120.dp), iconSize = 30.dp)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = EdType.h1,
                    color = ed.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = EdType.caps,
                    color = ed.inkFaint,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Row(
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(ed.blue)
                        .clickable(onClick = onPlayAll)
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EdIcon(EdIcons.Play, "شغّل الكل", tint = ed.blueOn, size = 16.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("شغّل الكل", style = EdType.title, color = ed.blueOn)
                }
            }
        }

        EdRule()

        if (songs.isEmpty()) {
            EdEmpty(
                title = emptyTitle,
                hint = emptyHint,
                modifier = Modifier.padding(horizontal = EdSpace.screenX),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 172.dp)) {
                itemsIndexed(songs, key = { _, s -> s.id }) { i, song ->
                    Row(Modifier.padding(horizontal = EdSpace.screenX), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            EdTrackRow(
                                index = i + 1,
                                title = song.displayTitle,
                                subtitle = song.displayArtist,
                                durationMs = song.durationMs,
                                playing = nowPlaying.songId == song.id,
                                coverSongId = song.id,
                                onClick = { onPlaySong(song) },
                            )
                        }
                        rowAction?.invoke(song)
                    }
                }
            }
        }
    }
}
