package com.qafost.asmaany.ui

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "رجوع",
                onClick = onBack,
                size = 40.dp,
                background = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.06f),
                iconSize = 20.dp,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Artwork(
                songId = songId,
                seed = seed,
                modifier = Modifier.size(112.dp),
                shape = if (roundArt) RoundedCornerShape(56.dp) else RoundedCornerShape(20.dp),
                iconSize = 30.dp,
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
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onPlayAll)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Ink, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("شغّل الكل", style = MaterialTheme.typography.titleMedium, color = Accent)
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
        LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)) {
            items(album.songs, key = { it.id }) { song ->
                SongRow(
                    song = song,
                    isCurrent = nowPlaying.songId == song.id,
                    isPlaying = nowPlaying.isPlaying,
                    onClick = { onPlaySong(song) },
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
        LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)) {
            items(artist.songs, key = { it.id }) { song ->
                SongRow(
                    song = song,
                    isCurrent = nowPlaying.songId == song.id,
                    isPlaying = nowPlaying.isPlaying,
                    onClick = { onPlaySong(song) },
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
                            shape = RoundedCornerShape(8.dp),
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
