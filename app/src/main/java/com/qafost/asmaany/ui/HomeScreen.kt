package com.qafost.asmaany.ui

import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Settings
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Album
import com.qafost.asmaany.data.Artist
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState
import java.util.Calendar

@Composable
fun HomeScreen(
    songs: List<Song>,
    albums: List<Album>,
    artists: List<Artist>,
    nowPlaying: NowPlayingState,
    onPlaySong: (Song) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val hero = albums.firstOrNull()
    val colors = rememberArtColors(hero?.artSong?.id, hero?.name.orEmpty())

    GradientBackdrop(primary = colors.first, secondary = colors.second) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 132.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = greeting(),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text("أسمعني", style = MaterialTheme.typography.displayLarge)
                    }
                    CircleIconButton(
                        icon = Lucide.Search,
                        contentDescription = "بحث",
                        onClick = onOpenSearch,
                        size = 42.dp,
                        background = SoftButton,
                    )
                    Spacer(Modifier.width(8.dp))
                    CircleIconButton(
                        icon = Lucide.Settings,
                        contentDescription = "الإعدادات",
                        onClick = onOpenSettings,
                        size = 42.dp,
                        background = SoftButton,
                    )
                }
            }

            if (hero != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp)
                            .height(216.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable { hero.songs.firstOrNull()?.let(onPlaySong) },
                    ) {
                        Artwork(
                            songId = hero.artSong?.id,
                            seed = hero.name,
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(26.dp),
                            iconSize = 52.dp,
                            showIcon = false,
                        )
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Ink.copy(alpha = 0.85f)),
                                    ),
                                ),
                        )
                        Column(
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                        ) {
                            Text(
                                text = "كمّل من هنا",
                                style = MaterialTheme.typography.labelSmall,
                                color = Accent,
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = hero.name,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(text = hero.artist, style = MaterialTheme.typography.bodyMedium)
                        }
                        Box(Modifier.align(Alignment.BottomEnd).padding(18.dp)) {
                            AccentPlayButton(
                                isPlaying = nowPlaying.isPlaying,
                                onClick = { hero.songs.firstOrNull()?.let(onPlaySong) },
                                size = 54.dp,
                                iconSize = 24.dp,
                            )
                        }
                    }
                }
            }

            if (albums.isNotEmpty()) {
                item { SectionHeader("ألبومات", Modifier.padding(top = 20.dp)) }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(albums, key = { it.id }) { album ->
                            AlbumCard(album) { onOpenAlbum(album) }
                        }
                    }
                }
            }

            if (artists.isNotEmpty()) {
                item { SectionHeader("فنانين", Modifier.padding(top = 20.dp)) }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(artists, key = { it.name }) { artist ->
                            ArtistBubble(artist) { onOpenArtist(artist) }
                        }
                    }
                }
            }

            item { SectionHeader("أحدث ما ضفت", Modifier.padding(top = 20.dp)) }
            items(songs.take(8), key = { it.id }) { song ->
                SongMediaRow(
                    song = song,
                    nowPlaying = nowPlaying,
                    onClick = { onPlaySong(song) },
                    onPlay = { onPlaySong(song) },
                )
            }

            item {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(Accent))
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = "كل الأغاني من تليفونك · من غير نت",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                    )
                }
            }
        }
    }
}

private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..11 -> "صباح الخير"
        in 12..16 -> "نهارك سعيد"
        in 17..21 -> "مساء الخير"
        else -> "سهران؟"
    }
}
