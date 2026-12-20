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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
) {
    val hero = albums.firstOrNull()
    val recent = songs.take(10)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text(
                    text = greeting(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "أسمعني",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${formatSongCount(songs.size)} على تليفونك",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        if (hero != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(226.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { onPlaySong(hero.songs.first()) },
                ) {
                    Artwork(
                        songId = hero.artSong?.id,
                        seed = hero.name,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(26.dp),
                        iconSize = 56.dp,
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Ink.copy(alpha = 0.92f)),
                                ),
                            ),
                    )
                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                    ) {
                        Text(
                            text = "شغّلها من هنا",
                            style = MaterialTheme.typography.labelSmall,
                            color = Accent,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = hero.name,
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = hero.artist,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(18.dp),
                    ) {
                        RoundIconButton(
                            icon = Icons.Rounded.PlayArrow,
                            contentDescription = "تشغيل",
                            onClick = { onPlaySong(hero.songs.first()) },
                            size = 54.dp,
                            background = Accent,
                            tint = Ink,
                            iconSize = 28.dp,
                        )
                    }
                }
            }
        }

        if (albums.isNotEmpty()) {
            item { SectionHeader("ألبومات", Modifier.padding(top = 18.dp)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(albums, key = { it.id }) { album ->
                        AlbumCard(album) { onOpenAlbum(album) }
                    }
                }
            }
        }

        if (artists.isNotEmpty()) {
            item { SectionHeader("فنانين", Modifier.padding(top = 18.dp)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(artists, key = { it.name }) { artist ->
                        ArtistBubble(artist) { onOpenArtist(artist) }
                    }
                }
            }
        }

        item { SectionHeader("أحدث ما ضفت", Modifier.padding(top = 18.dp)) }
        items(recent, key = { it.id }) { song ->
            SongRow(
                song = song,
                isCurrent = nowPlaying.songId == song.id,
                isPlaying = nowPlaying.isPlaying,
                onClick = { onPlaySong(song) },
            )
        }

        if (nowPlaying.hasItem) {
            item { Spacer(Modifier.height(8.dp)) }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(Accent))
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = "شغال دلوقتي: ${nowPlaying.title}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = TextSecondary,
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
