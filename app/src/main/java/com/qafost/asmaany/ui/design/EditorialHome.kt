package com.qafost.asmaany.ui.design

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Album
import com.qafost.asmaany.data.Artist
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState
import com.qafost.asmaany.ui.formatDuration
import com.qafost.asmaany.ui.rememberArtColors

/**
 * الرئيسية التحريرية: علامة «أسمعني»، غلاف الأغنية الشغالة كبطل،
 * وقايمة نصّية مرقّمة. مفيش كروت، والخلفية بتاخد مناخها من الغلاف.
 */
@Composable
fun EditorialHome(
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
    val ed = LocalEd.current
    val heroAlbum = albums.firstOrNull()
    val artColors = rememberArtColors(
        songId = if (nowPlaying.hasItem) nowPlaying.artworkSongId else heroAlbum?.artSong?.id,
        fallbackSeed = if (nowPlaying.hasItem) nowPlaying.title else heroAlbum?.name.orEmpty(),
    )
    EdMood(artColors) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    EdWordmark(Modifier.weight(1f))
                    EdIcon(EdIcons.Lens, "بحث", tint = ed.inkDim, size = 21.dp, onClick = onOpenSearch)
                    Spacer(Modifier.width(20.dp))
                    EdIcon(EdIcons.Sliders, "الإعدادات", tint = ed.inkDim, size = 21.dp, onClick = onOpenSettings)
                }
                EdRule()
            }

            if (nowPlaying.hasItem) {
                item { NowPlayingHero(nowPlaying) }
            } else if (heroAlbum != null) {
                item { AlbumHero(heroAlbum) { heroAlbum.songs.firstOrNull()?.let(onPlaySong) } }
            }

            if (albums.isNotEmpty()) {
                item {
                    EdSection(
                        "ألبومات",
                        Modifier.padding(top = EdSpace.section, start = EdSpace.screenX, end = EdSpace.screenX),
                        trailing = "الكل",
                    )
                }
                itemsIndexed(albums.chunked(2), key = { _, pair -> pair.first().id }) { row, pair ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                start = EdSpace.screenX,
                                end = EdSpace.screenX,
                                top = if (row == 0) EdSpace.item else 20.dp,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(EdSpace.item),
                    ) {
                        pair.forEach { album ->
                            EdCoverTile(
                                songId = album.artSong?.id,
                                seed = album.name,
                                title = album.name,
                                subtitle = album.artist,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenAlbum(album) },
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            if (artists.isNotEmpty()) {
                item {
                    EdSection(
                        "فنانين",
                        Modifier.padding(top = EdSpace.section, start = EdSpace.screenX, end = EdSpace.screenX),
                    )
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = EdSpace.screenX),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.padding(top = EdSpace.item),
                    ) {
                        items(artists, key = { it.name }) { artist ->
                            EdArtistCircle(
                                name = artist.name,
                                size = 76.dp,
                                onClick = { onOpenArtist(artist) },
                            )
                        }
                    }
                }
            }

            item {
                EdSection(
                    "مكتبتك",
                    Modifier.padding(top = EdSpace.section, start = EdSpace.screenX, end = EdSpace.screenX),
                    trailing = "الأحدث",
                )
            }
            itemsIndexed(songs.take(40), key = { _, s -> s.id }) { i, song ->
                Column(Modifier.padding(horizontal = EdSpace.screenX)) {
                    EdTrackRow(
                        index = i + 1,
                        title = song.displayTitle,
                        subtitle = listOf(song.displayArtist, song.displayAlbum)
                            .filter { it.isNotBlank() }
                            .distinct()
                            .joinToString(" · "),
                        durationMs = song.durationMs,
                        playing = nowPlaying.songId == song.id,
                        coverSongId = song.id,
                        onClick = { onPlaySong(song) },
                    )
                }
            }

            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = EdSpace.screenX, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EdCaps("من تليفونك · من غير نت", color = ed.inkFaint)
                }
            }
        }
    }
}

/** بطل «قيد التشغيل»: غلاف + شارة نابضة + الاسم + شريط تقدم رفيع. */
@Composable
private fun NowPlayingHero(state: NowPlayingState) {
    val ed = LocalEd.current
    val progress = if (state.durationMs > 0) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = EdSpace.screenX, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EdCover(
            songId = state.artworkSongId,
            seed = state.title,
            modifier = Modifier.size(150.dp),
            corner = 20.dp,
        )
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            EdNowBadge(if (state.isRadio) "بث مباشر" else "قيد التشغيل")
            Text(
                text = state.title,
                style = EdType.h2,
                color = ed.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 9.dp),
            )
            if (state.subtitle.isNotBlank()) {
                Text(
                    text = state.subtitle,
                    style = EdType.body,
                    color = ed.inkDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (state.durationMs > 0) {
                EdProgress(progress, Modifier.padding(top = 12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "-" + formatDuration(state.durationMs - state.positionMs),
                        style = EdType.time,
                        color = ed.inkFaint,
                    )
                    Text(formatDuration(state.durationMs), style = EdType.time, color = ed.inkFaint)
                }
            }
        }
    }
}

/** بطل بديل لما مفيش حاجة شغالة: أول ألبوم في المكتبة. */
@Composable
private fun AlbumHero(album: Album, onPlay: () -> Unit) {
    val ed = LocalEd.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = EdSpace.screenX, vertical = 20.dp)
            .clickable(onClick = onPlay),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EdCover(
            songId = album.artSong?.id,
            seed = album.name,
            modifier = Modifier.size(150.dp),
            corner = 20.dp,
        )
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            EdCaps("من مكتبتك", color = ed.inkFaint)
            Text(
                text = album.name,
                style = EdType.h2,
                color = ed.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 9.dp),
            )
            if (album.artist.isNotBlank()) {
                Text(
                    text = album.artist,
                    style = EdType.body,
                    color = ed.inkDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Text(
                text = "شغّل الألبوم",
                style = EdType.meta,
                color = ed.copperInk,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

/** صف ألبومات أفقي بسيط — يُستخدم في المكتبة والبحث كمان. */
@Composable
fun EdAlbumRow(albums: List<Album>, onOpenAlbum: (Album) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = EdSpace.screenX),
        horizontalArrangement = Arrangement.spacedBy(EdSpace.item),
    ) {
        items(albums, key = { it.id }) { album ->
            EdCoverTile(
                songId = album.artSong?.id,
                seed = album.name,
                title = album.name,
                subtitle = album.artist,
                size = 148.dp,
                onClick = { onOpenAlbum(album) },
            )
        }
    }
}

/** صف فنّانين أفقي بالدواير — نفس اللغة في كل الشاشات. */
@Composable
fun EdArtistRow(artists: List<Artist>, onOpenArtist: (Artist) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = EdSpace.screenX),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.padding(top = EdSpace.item),
    ) {
        items(artists, key = { it.name }) { artist ->
            EdArtistCircle(name = artist.name, size = 76.dp, onClick = { onOpenArtist(artist) })
        }
    }
}

/** فاصل رأسي بسيط يستخدم كمسافة أسفل الشاشات. */
@Composable
fun EdBottomSpacer() {
    Spacer(Modifier.height(24.dp))
}
