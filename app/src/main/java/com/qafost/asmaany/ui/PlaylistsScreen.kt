package com.qafost.asmaany.ui

import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ListMusic
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.Trash2
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Playlist
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState

@Composable
fun PlaylistsScreen(
    playlists: List<Playlist>,
    songs: List<Song>,
    nowPlaying: NowPlayingState,
    onCreate: (String) -> Unit,
    onOpen: (Playlist) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("قوايمك", style = MaterialTheme.typography.headlineMedium)
                Text("${playlists.size} قايمة", style = MaterialTheme.typography.labelSmall)
            }
            CircleIconButton(
                icon = Lucide.Plus,
                contentDescription = "قايمة جديدة",
                onClick = { showDialog = true },
                size = 42.dp,
                background = Accent,
                tint = Ink,
            )
        }

        if (playlists.isEmpty()) {
            EmptyState(
                title = "مفيش قوايم لسه",
                subtitle = "اعمل قايمة وحدّد الأغاني اللي تحبها فيها — كل ده على تليفونك.",
                icon = Lucide.ListMusic,
                actionLabel = "قايمة جديدة",
                onAction = { showDialog = true },
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 172.dp)) {
                items(playlists, key = { it.id }) { playlist ->
                    val count = playlist.songIds.count { id -> songs.any { it.id == id } }
                    val firstSong = playlist.songIds.firstOrNull()?.let { id -> songs.firstOrNull { it.id == id } }
                    MediaRow(
                        songId = firstSong?.id,
                        title = playlist.name,
                        subtitle = formatSongCount(count),
                        onClick = { onOpen(playlist) },
                        onPlay = { onOpen(playlist) },
                        seed = playlist.name,
                    )
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Card,
            title = { Text("قايمة جديدة", style = MaterialTheme.typography.titleLarge) },
            text = {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("اسم القايمة", color = TextTertiary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CardSoft,
                        unfocusedContainerColor = CardSoft,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onCreate(name.trim())
                        name = ""
                        showDialog = false
                    }
                }) { Text("اعملها", color = Accent) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("إلغاء", color = TextSecondary) }
            },
        )
    }
}

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    songs: List<Song>,
    nowPlaying: NowPlayingState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onAddSongs: () -> Unit,
    onRemoveSong: (Song) -> Unit,
) {
    val playlistSongs = remember(playlist, songs) {
        playlist.songIds.mapNotNull { id -> songs.firstOrNull { it.id == id } }
    }

    com.qafost.asmaany.ui.design.EdCollectionPage(
        title = playlist.name,
        subtitle = formatSongCount(playlistSongs.size),
        artSongId = playlistSongs.firstOrNull()?.id,
        seed = playlist.name,
        songs = playlistSongs,
        nowPlaying = nowPlaying,
        onBack = onBack,
        onPlayAll = onPlayAll,
        onPlaySong = onPlaySong,
        emptyTitle = "القايمة فاضية",
        emptyHint = "دوس + فوق واختار من مكتبتك.",
        trailing = {
            com.qafost.asmaany.ui.design.EdIcon(
                com.qafost.asmaany.ui.design.EdIcons.Plus,
                "أضف أغاني",
                tint = com.qafost.asmaany.ui.design.LocalEd.current.copperInk,
                size = 22.dp,
                onClick = onAddSongs,
            )
        },
        rowAction = { song ->
            com.qafost.asmaany.ui.design.EdIcon(
                com.qafost.asmaany.ui.design.EdIcons.Trash,
                "شيل من القايمة",
                tint = com.qafost.asmaany.ui.design.LocalEd.current.inkFaint,
                size = 17.dp,
                onClick = { onRemoveSong(song) },
            )
        },
    )
}
