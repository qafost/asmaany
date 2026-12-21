package com.qafost.asmaany.ui

import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Play
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.qafost.asmaany.data.Album
import com.qafost.asmaany.data.Artist
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState

@Composable
fun AlbumDetailScreen(
    album: Album,
    nowPlaying: NowPlayingState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlaySong: (Song) -> Unit,
) {
    com.qafost.asmaany.ui.design.EdCollectionPage(
        title = album.name,
        subtitle = "${album.artist} · ${formatSongCount(album.songs.size)}",
        artSongId = album.artSong?.id,
        seed = album.name,
        songs = album.songs,
        nowPlaying = nowPlaying,
        onBack = onBack,
        onPlayAll = onPlayAll,
        onPlaySong = onPlaySong,
        emptyTitle = "الألبوم فاضي",
        emptyHint = "مفيش أغاني متعرّفة في الألبوم ده.",
    )
}

@Composable
fun ArtistDetailScreen(
    artist: Artist,
    nowPlaying: NowPlayingState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlaySong: (Song) -> Unit,
) {
    com.qafost.asmaany.ui.design.EdCollectionPage(
        title = artist.name,
        subtitle = formatSongCount(artist.songs.size),
        artSongId = artist.artSong?.id,
        seed = artist.name,
        songs = artist.songs,
        nowPlaying = nowPlaying,
        onBack = onBack,
        onPlayAll = onPlayAll,
        onPlaySong = onPlaySong,
        roundArt = true,
        emptyTitle = "مفيش أغاني للفنان ده",
        emptyHint = "الفنان ده ملوش أغاني متعرّفة على تليفونك.",
    )
}

@Composable
fun SongPickerPage(
    songs: List<Song>,
    onDone: () -> Unit,
    onPick: (Song) -> Unit,
) {
    val ed = com.qafost.asmaany.ui.design.LocalEd.current
    com.qafost.asmaany.ui.design.EdPage(
        title = "اختار أغاني",
        onBack = onDone,
        trailing = {
            Text(
                text = "خلصت",
                style = com.qafost.asmaany.ui.design.EdType.meta,
                color = ed.copperInk,
                modifier = Modifier.clickable(onClick = onDone),
            )
        },
    ) {
        LazyColumn(contentPadding = PaddingValues(bottom = 172.dp)) {
            items(songs, key = { it.id }) { song ->
                Row(Modifier.padding(horizontal = com.qafost.asmaany.ui.design.EdSpace.screenX)) {
                    com.qafost.asmaany.ui.design.EdTrackRow(
                        index = null,
                        title = song.displayTitle,
                        subtitle = song.displayArtist.ifBlank { formatDuration(song.durationMs) },
                        durationMs = song.durationMs,
                        coverSongId = song.id,
                        onClick = { onPick(song) },
                    )
                }
            }
        }
    }
}

@Composable
fun FolderDetailScreen(
    folderName: String,
    songs: List<Song>,
    nowPlaying: NowPlayingState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlaySong: (Song) -> Unit,
) {
    com.qafost.asmaany.ui.design.EdCollectionPage(
        title = folderName,
        subtitle = formatSongCount(songs.size),
        artSongId = songs.firstOrNull()?.id,
        seed = folderName,
        songs = songs,
        nowPlaying = nowPlaying,
        onBack = onBack,
        onPlayAll = onPlayAll,
        onPlaySong = onPlaySong,
        emptyTitle = "الفولدر فاضي",
        emptyHint = "مفيش أغاني في الفولدر ده.",
    )
}
