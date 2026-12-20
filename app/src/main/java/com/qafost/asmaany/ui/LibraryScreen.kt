package com.qafost.asmaany.ui

import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Ellipsis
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Album
import com.qafost.asmaany.data.Artist
import com.qafost.asmaany.data.ListenStats
import com.qafost.asmaany.data.Playlist
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState

@Composable
fun LibraryScreen(
    songs: List<Song>,
    albums: List<Album>,
    artists: List<Artist>,
    favorites: List<Song>,
    folders: List<Pair<String, List<Song>>>,
    nowPlaying: NowPlayingState,
    onPlaySong: (Song) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onOpenFolder: (String, List<Song>) -> Unit,
    onOpenTools: () -> Unit,
    playlists: List<Playlist>,
    onCreatePlaylist: (String) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    stats: ListenStats,
    onOpenSmart: (String, List<Song>) -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("مكتبتي", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            CircleIconButton(
                icon = Lucide.Ellipsis,
                contentDescription = "ضبط المكتبة",
                onClick = onOpenTools,
                size = 38.dp,
                background = SoftButton,
                tint = TextSecondary,
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { FilterChip("الكل", tab == 0) { tab = 0 } }
            item { FilterChip("المفضلة", tab == 1) { tab = 1 } }
            item { FilterChip("ألبومات", tab == 2) { tab = 2 } }
            item { FilterChip("فنانين", tab == 3) { tab = 3 } }
            item { FilterChip("فولدرات", tab == 4) { tab = 4 } }
            item { FilterChip("قوايم", tab == 5) { tab = 5 } }
        }
        Spacer(Modifier.height(12.dp))

        when (tab) {
            0 -> LazyColumn(contentPadding = PaddingValues(bottom = 132.dp)) {
                items(songs, key = { it.id }) { song ->
                    SongMediaRow(
                        song = song,
                        nowPlaying = nowPlaying,
                        onClick = { onPlaySong(song) },
                        onPlay = { onPlaySong(song) },
                    )
                }
            }

            1 -> {
                if (favorites.isEmpty()) {
                    EmptyState(
                        title = "مفيش مفضلة لسه",
                        subtitle = "دوس على القلب في شاشة التشغيل والأغنية هتتحفظ هنا.",
                        icon = Lucide.Ellipsis,
                    )
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 132.dp)) {
                        items(favorites, key = { it.id }) { song ->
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

            2 -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 22.dp, end = 22.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                items(albums, key = { it.id }) { album ->
                    Column(Modifier.clickable { onOpenAlbum(album) }) {
                        Artwork(
                            songId = album.artSong?.id,
                            seed = album.name,
                            modifier = Modifier.fillMaxWidth().height(152.dp),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                            iconSize = 30.dp,
                        )
                        Spacer(Modifier.height(9.dp))
                        Text(
                            album.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            album.artist,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            5 -> Column(Modifier.fillMaxSize()) {
                SmartPlaylistSection(
                    playlists = smartPlaylists(songs, stats),
                    onOpen = { onOpenSmart(it.title, it.songs) },
                )
                PlaylistsScreen(
                playlists = playlists,
                songs = songs,
                nowPlaying = nowPlaying,
                    onCreate = onCreatePlaylist,
                    onOpen = onOpenPlaylist,
                )
            }

            4 -> LazyColumn(contentPadding = PaddingValues(bottom = 132.dp)) {
                items(folders, key = { it.first }) { entry ->
                    MediaRow(
                        songId = entry.second.firstOrNull()?.id,
                        title = entry.first,
                        subtitle = formatSongCount(entry.second.size),
                        onClick = { onOpenFolder(entry.first, entry.second) },
                        onPlay = { entry.second.firstOrNull()?.let(onPlaySong) },
                        seed = entry.first,
                    )
                }
            }

            else -> LazyColumn(contentPadding = PaddingValues(bottom = 132.dp)) {
                items(artists, key = { it.name }) { artist ->
                    MediaRow(
                        songId = artist.artSong?.id,
                        title = artist.name,
                        subtitle = formatSongCount(artist.songs.size),
                        onClick = { onOpenArtist(artist) },
                        onPlay = { artist.songs.firstOrNull()?.let(onPlaySong) },
                        round = true,
                        seed = artist.name,
                    )
                }
            }
        }
    }
}
