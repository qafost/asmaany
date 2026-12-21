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
fun SongPickerDialog(
    songs: List<Song>,
    onDismiss: () -> Unit,
    onPick: (Song) -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Card,
        title = { Text("اختار أغاني", style = MaterialTheme.typography.titleLarge) },
        text = {
            LazyColumn(modifier = Modifier.height(360.dp)) {
                items(songs, key = { it.id }) { song ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(song) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        Artwork(
                            songId = song.id,
                            seed = song.displayAlbum,
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(10.dp),
                            iconSize = 14.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                song.displayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                song.displayArtist.ifBlank { formatDuration(song.durationMs) },
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("خلصت", color = Accent)
            }
        },
    )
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
