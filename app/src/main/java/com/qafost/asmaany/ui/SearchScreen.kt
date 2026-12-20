package com.qafost.asmaany.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Album
import com.qafost.asmaany.data.Artist
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState

@Composable
fun SearchScreen(
    songs: List<Song>,
    albums: List<Album>,
    artists: List<Artist>,
    nowPlaying: NowPlayingState,
    onPlaySong: (Song) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim()

    val matchedSongs = remember(q, songs) {
        if (q.isBlank()) emptyList() else songs.filter {
            it.displayTitle.contains(q, true) || it.displayArtist.contains(q, true) || it.displayAlbum.contains(q, true)
        }
    }
    val matchedAlbums = remember(q, albums) {
        if (q.isBlank()) emptyList() else albums.filter { it.name.contains(q, true) || it.artist.contains(q, true) }
    }
    val matchedArtists = remember(q, artists) {
        if (q.isBlank()) emptyList() else artists.filter { it.name.contains(q, true) }
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.statusBarsPadding().padding(horizontal = 22.dp, vertical = 14.dp)) {
            Text("دوّر", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Card)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary)
                Spacer(Modifier.height(0.dp))
                Box(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    if (query.isEmpty()) {
                        Text("اسم أغنية أو فنان أو ألبوم", style = MaterialTheme.typography.bodyMedium, color = TextTertiary)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = TextPrimary,
                            fontSize = MaterialTheme.typography.titleMedium.fontSize,
                            fontFamily = Arabic,
                        ),
                        cursorBrush = SolidColor(Accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    CircleIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "مسح",
                        onClick = { query = "" },
                        size = 26.dp,
                        background = Color.White.copy(alpha = 0.08f),
                        tint = TextSecondary,
                        iconSize = 14.dp,
                    )
                }
            }
        }

        when {
            q.isBlank() -> EmptyState(
                title = "ابحث في مكتبتك",
                subtitle = "اكتب حرف واحد ونبدأ ندور في الأغاني والألبومات والفنانين اللي على تليفونك.",
                icon = Icons.Rounded.Search,
            )

            matchedSongs.isEmpty() && matchedAlbums.isEmpty() && matchedArtists.isEmpty() -> EmptyState(
                title = "مفيش نتايج",
                subtitle = "جرّب كلمة تانية — كل البحث بيحصل على تليفونك، من غير نت.",
                icon = Icons.Rounded.Search,
            )

            else -> LazyColumn(contentPadding = PaddingValues(bottom = 22.dp)) {
                if (matchedArtists.isNotEmpty()) {
                    item { SectionHeader("فنانين") }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 22.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            items(matchedArtists, key = { it.name }) { artist ->
                                ArtistBubble(artist) { onOpenArtist(artist) }
                            }
                        }
                    }
                }
                if (matchedAlbums.isNotEmpty()) {
                    item { SectionHeader("ألبومات") }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 22.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(matchedAlbums, key = { it.id }) { album ->
                                AlbumCard(album) { onOpenAlbum(album) }
                            }
                        }
                    }
                }
                if (matchedSongs.isNotEmpty()) {
                    item { SectionHeader("أغاني") }
                    items(matchedSongs.take(40), key = { it.id }) { song ->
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
    }
}
