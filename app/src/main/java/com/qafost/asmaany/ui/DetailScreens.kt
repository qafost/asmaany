package com.qafost.asmaany.ui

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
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
fun DetailHeader(
    title: String,
    subtitle: String,
    songId: Long?,
    seed: String,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    roundArt: Boolean = false,
) {
    Column(Modifier.fillMaxWidth().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "رجوع",
                onClick = onBack,
                size = 40.dp,
                background = Color.White.copy(alpha = 0.07f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Artwork(
                songId = songId,
                seed = seed,
                modifier = Modifier.size(116.dp),
                shape = if (roundArt) CircleShape else RoundedCornerShape(22.dp),
                iconSize = 28.dp,
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Accent)
                        .clickable(onClick = onPlayAll)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Ink, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("شغّل الكل", style = MaterialTheme.typography.titleMedium, color = Ink)
                }
            }
        }
    }
}

@Composable
fun AlbumDetailScreen(
    album: Album,
    nowPlaying: NowPlayingState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlaySong: (Song) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        DetailHeader(
            title = album.name,
            subtitle = "${album.artist} · ${formatSongCount(album.songs.size)}",
            songId = album.artSong?.id,
            seed = album.name,
            onBack = onBack,
            onPlayAll = onPlayAll,
        )
        LazyColumn(contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)) {
            items(album.songs, key = { it.id }) { song ->
                SongMediaRow(
                    song = song,
                    nowPlaying = nowPlaying,
                    onClick = { onPlaySong(song) },
                    onPlay = { onPlaySong(song) },
                )
            }
        }
    }
}

@Composable
fun ArtistDetailScreen(
    artist: Artist,
    nowPlaying: NowPlayingState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlaySong: (Song) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        DetailHeader(
            title = artist.name,
            subtitle = formatSongCount(artist.songs.size),
            songId = artist.artSong?.id,
            seed = artist.name,
            onBack = onBack,
            onPlayAll = onPlayAll,
            roundArt = true,
        )
        LazyColumn(contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)) {
            items(artist.songs, key = { it.id }) { song ->
                SongMediaRow(
                    song = song,
                    nowPlaying = nowPlaying,
                    onClick = { onPlaySong(song) },
                    onPlay = { onPlaySong(song) },
                )
            }
        }
    }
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
                                song.displayArtist,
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
    Column(Modifier.fillMaxSize()) {
        DetailHeader(
            title = folderName,
            subtitle = formatSongCount(songs.size),
            songId = songs.firstOrNull()?.id,
            seed = folderName,
            onBack = onBack,
            onPlayAll = onPlayAll,
        )
        LazyColumn(contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)) {
            items(songs, key = { it.id }) { song ->
                SongMediaRow(
                    song = song,
                    nowPlaying = nowPlaying,
                    onClick = { onPlaySong(song) },
                    onPlay = { onPlaySong(song) },
                )
            }
        }
    }
}
