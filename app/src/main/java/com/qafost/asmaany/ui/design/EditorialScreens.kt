package com.qafost.asmaany.ui.design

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Album
import com.qafost.asmaany.data.Artist
import com.qafost.asmaany.data.ListenStats
import com.qafost.asmaany.data.Playlist
import com.qafost.asmaany.data.RadioStation
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState
import com.qafost.asmaany.data.ArabicText
import com.qafost.asmaany.ui.rememberArtColors
import com.qafost.asmaany.ui.smartPlaylists

/** تابات المكتبة كنصوص بخط تحتها نحاسي — مفيش شرائح. */
@Composable
private fun EdTabRow(titles: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val ed = LocalEd.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = EdSpace.screenX),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        itemsIndexed(titles) { i, title ->
            Column(Modifier.clickable { onSelect(i) }) {
                Text(
                    text = title,
                    style = EdType.title,
                    color = if (i == selected) ed.ink else ed.inkFaint,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(if (i == selected) ed.copper else androidx.compose.ui.graphics.Color.Transparent),
                )
            }
        }
    }
}

/** المكتبة: الكل / المفضلة / ألبومات / فنانين / فولدرات / قوايم. */
@Composable
fun EditorialLibrary(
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
    val ed = LocalEd.current
    var tab by remember { mutableIntStateOf(0) }
    var newPlaylist by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    val artColors = rememberArtColors(nowPlaying.artworkSongId, nowPlaying.title)
    val smart = remember(songs, stats) { smartPlaylists(songs, stats) }

    EdMood(artColors) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = EdSpace.screenX, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("مكتبتك", style = EdType.h1, color = ed.ink, modifier = Modifier.weight(1f))
                EdIcon(EdIcons.Sliders, "ضبط المكتبة", tint = ed.inkDim, size = 21.dp, onClick = onOpenTools)
            }
            EdRule()
            EdTabRow(
                titles = listOf("الكل", "المفضلة", "ألبومات", "فنانين", "فولدرات", "قوايم"),
                selected = tab,
                onSelect = { tab = it },
            )
            EdRule()

            when (tab) {
                0 -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    itemsIndexed(songs, key = { _, s -> s.id }) { i, song ->
                        Column(Modifier.padding(horizontal = EdSpace.screenX)) {
                            EdTrackRow(
                                index = i + 1,
                                title = song.displayTitle,
                                subtitle = song.displayArtist,
                                durationMs = song.durationMs,
                                playing = nowPlaying.songId == song.id,
                                coverSongId = song.id,
                                onClick = { onPlaySong(song) },
                            )
                        }
                    }
                }

                1 -> if (favorites.isEmpty()) {
                    EdEmpty(
                        "مفيش مفضلة لسه",
                        "دوس على القلب في المشغل، والأغنية هتتحفظ هنا.",
                        Modifier.padding(horizontal = EdSpace.screenX),
                    )
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                        itemsIndexed(favorites, key = { _, s -> s.id }) { i, song ->
                            Column(Modifier.padding(horizontal = EdSpace.screenX)) {
                                EdTrackRow(
                                    index = i + 1,
                                    title = song.displayTitle,
                                    subtitle = song.displayArtist,
                                    durationMs = song.durationMs,
                                    playing = nowPlaying.songId == song.id,
                                    onClick = { onPlaySong(song) },
                                )
                            }
                        }
                    }
                }

                2 -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(albums, key = { it.id }) { album ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpenAlbum(album) }
                                .padding(horizontal = EdSpace.screenX, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EdCover(
                                songId = album.artSong?.id,
                                seed = album.name,
                                modifier = Modifier.size(52.dp),
                                corner = 20.dp,
                                iconSize = 16.dp,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    album.name,
                                    style = EdType.title,
                                    color = ed.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    listOf(album.artist, "${album.songs.size} أغنية")
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · "),
                                    style = EdType.meta,
                                    color = ed.inkDim,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        EdRule(Modifier.padding(horizontal = EdSpace.screenX))
                    }
                }

                3 -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(artists, key = { it.name }) { artist ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpenArtist(artist) }
                                .padding(horizontal = EdSpace.screenX, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EdArtistCircle(
                                name = artist.name,
                                size = 46.dp,
                                showName = false,
                                onClick = { onOpenArtist(artist) },
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(artist.name, style = EdType.title, color = ed.ink, maxLines = 1)
                                Text(
                                    "${artist.songs.size} أغنية",
                                    style = EdType.meta,
                                    color = ed.inkDim,
                                )
                            }
                        }
                        EdRule(Modifier.padding(horizontal = EdSpace.screenX))
                    }
                }

                4 -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(folders, key = { it.first }) { (name, list) ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFolder(name, list) }
                                .padding(horizontal = EdSpace.screenX, vertical = 15.dp),
                        ) {
                            Text(name, style = EdType.title, color = ed.ink, maxLines = 1)
                            Text("${list.size} أغنية", style = EdType.meta, color = ed.inkDim)
                        }
                        EdRule(Modifier.padding(horizontal = EdSpace.screenX))
                    }
                }

                else -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { newPlaylist = true }
                                .padding(horizontal = EdSpace.screenX, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EdIcon(EdIcons.Plus, "قايمة جديدة", tint = ed.copperInk, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("قايمة جديدة", style = EdType.title, color = ed.copperInk)
                        }
                        EdRule(Modifier.padding(horizontal = EdSpace.screenX))
                    }
                    if (smart.isNotEmpty()) {
                        item {
                            EdSection(
                                "قوايم ذكية",
                                Modifier.padding(top = 10.dp, start = EdSpace.screenX, end = EdSpace.screenX),
                            )
                        }
                        items(smart, key = { it.title }) { item ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSmart(item.title, item.songs) }
                                    .padding(horizontal = EdSpace.screenX, vertical = 14.dp),
                            ) {
                                Text(item.title, style = EdType.title, color = ed.ink)
                                Text(item.subtitle, style = EdType.meta, color = ed.inkDim)
                            }
                            EdRule(Modifier.padding(horizontal = EdSpace.screenX))
                        }
                    }
                    if (playlists.isNotEmpty()) {
                        item {
                            EdSection(
                                "قوايمك",
                                Modifier.padding(top = 10.dp, start = EdSpace.screenX, end = EdSpace.screenX),
                            )
                        }
                        items(playlists, key = { it.id }) { playlist ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPlaylist(playlist) }
                                    .padding(horizontal = EdSpace.screenX, vertical = 14.dp),
                            ) {
                                Text(playlist.name, style = EdType.title, color = ed.ink)
                                Text(
                                    "${playlist.songIds.size} أغنية",
                                    style = EdType.meta,
                                    color = ed.inkDim,
                                )
                            }
                            EdRule(Modifier.padding(horizontal = EdSpace.screenX))
                        }
                    }
                }
            }
        }
    }

    if (newPlaylist) {
        AlertDialog(
            onDismissRequest = { newPlaylist = false },
            containerColor = ed.bg,
            title = { Text("قايمة جديدة", style = EdType.h3, color = ed.ink) },
            text = {
                BasicTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    textStyle = TextStyle(color = ed.ink),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) onCreatePlaylist(newName.trim())
                    newName = ""
                    newPlaylist = false
                }) { Text("اعملها", style = EdType.title, color = ed.copperInk) }
            },
            dismissButton = {
                TextButton(onClick = { newPlaylist = false }) {
                    Text("إلغاء", style = EdType.title, color = ed.inkDim)
                }
            },
        )
    }
}

/** البحث: سطر كتابة تحته خط، والنتايج بنفس لغة القوايم. */
@Composable
fun EditorialSearch(
    songs: List<Song>,
    albums: List<Album>,
    artists: List<Artist>,
    nowPlaying: NowPlayingState,
    onPlaySong: (Song) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
) {
    val ed = LocalEd.current
    var query by remember { mutableStateOf("") }
    val q = query.trim()
    val matchedSongs = remember(q, songs) {
        if (q.isBlank()) emptyList() else songs.filter {
            ArabicText.matches(q, it.displayTitle, it.displayArtist, it.displayAlbum)
        }
    }
    val matchedAlbums = remember(q, albums) {
        if (q.isBlank()) emptyList() else albums.filter { ArabicText.matches(q, it.name, it.artist) }
    }
    val matchedArtists = remember(q, artists) {
        if (q.isBlank()) emptyList() else artists.filter { ArabicText.matches(q, it.name) }
    }
    val artColors = rememberArtColors(nowPlaying.artworkSongId, nowPlaying.title)

    EdMood(artColors) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = EdSpace.screenX, vertical = 14.dp),
            ) {
                Text("دوّر", style = EdType.h1, color = ed.ink)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EdIcon(EdIcons.Lens, "بحث", tint = ed.inkFaint, size = 20.dp)
                    Spacer(Modifier.width(12.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                "اسم أغنية، فنان، أو ألبوم",
                                style = EdType.title,
                                color = ed.inkFaint,
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = EdType.title.copy(color = ed.ink),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(ed.copper),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (query.isNotEmpty()) {
                        EdIcon(EdIcons.Close, "مسح", tint = ed.inkDim, size = 18.dp, onClick = { query = "" })
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .height(1.dp)
                        .background(if (q.isBlank()) ed.rule else ed.copper),
                )
            }

            when {
                q.isBlank() -> {
                    EdEmpty(
                        "ابدأ تكتب",
                        "البحث بيشتغل على مكتبتك كلها — وبيفهم العربي حتى لو الحروف مختلفة.",
                        Modifier.padding(horizontal = EdSpace.screenX),
                    )
                }

                matchedSongs.isEmpty() && matchedAlbums.isEmpty() && matchedArtists.isEmpty() -> {
                    EdEmpty(
                        "مفيش نتايج",
                        "جرّب كلمة تانية من اسم الأغنية أو الفنان.",
                        Modifier.padding(horizontal = EdSpace.screenX),
                    )
                }

                else -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    if (matchedArtists.isNotEmpty()) {
                        item { EdSection("فنانين", Modifier.padding(horizontal = EdSpace.screenX)) }
                        item { EdArtistRow(matchedArtists, onOpenArtist) }
                    }
                    if (matchedAlbums.isNotEmpty()) {
                        item {
                            EdSection(
                                "ألبومات",
                                Modifier.padding(top = 20.dp, start = EdSpace.screenX, end = EdSpace.screenX),
                            )
                        }
                        item { EdAlbumRow(matchedAlbums, onOpenAlbum) }
                    }
                    if (matchedSongs.isNotEmpty()) {
                        item {
                            EdSection(
                                "أغاني",
                                Modifier.padding(top = 20.dp, start = EdSpace.screenX, end = EdSpace.screenX),
                            )
                        }
                        itemsIndexed(matchedSongs.take(60), key = { _, s -> s.id }) { i, song ->
                            Column(Modifier.padding(horizontal = EdSpace.screenX)) {
                                EdTrackRow(
                                    index = i + 1,
                                    title = song.displayTitle,
                                    subtitle = song.displayArtist,
                                    durationMs = song.durationMs,
                                    playing = nowPlaying.songId == song.id,
                                    onClick = { onPlaySong(song) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** الراديو: محطات مصرية، صفوف نصّية وعلامة بث نحاسية. */
@Composable
fun EditorialRadio(
    stations: List<RadioStation>,
    nowPlaying: NowPlayingState,
    onPlayStation: (RadioStation) -> Unit,
    onToggle: () -> Unit,
) {
    val ed = LocalEd.current
    val artColors = rememberArtColors(nowPlaying.artworkSongId, nowPlaying.title)
    EdMood(artColors) {
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = EdSpace.screenX, vertical = 14.dp),
                ) {
                    Text("الراديو", style = EdType.h1, color = ed.ink)
                    Text(
                        "بث مباشر من مصر — بيشتغل على النت",
                        style = EdType.body,
                        color = ed.inkDim,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                EdRule()
            }
            itemsIndexed(stations, key = { _, s -> s.id }) { i, station ->
                val playing = nowPlaying.isRadio && nowPlaying.title == station.name
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { if (playing) onToggle() else onPlayStation(station) }
                        .padding(horizontal = EdSpace.screenX, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        (i + 1).toString().padStart(2, '0'),
                        style = EdType.time,
                        color = if (playing) ed.copperInk else ed.inkFaint,
                        modifier = Modifier.width(26.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            station.name,
                            style = EdType.title,
                            color = if (playing) ed.copperInk else ed.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            station.tagline,
                            style = EdType.meta,
                            color = ed.inkDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    EdIcon(
                        icon = if (playing && nowPlaying.isPlaying) EdIcons.Pause else EdIcons.Play,
                        contentDescription = if (playing) "إيقاف" else "تشغيل",
                        tint = if (playing) ed.copperInk else ed.inkDim,
                        size = 22.dp,
                        onClick = { if (playing) onToggle() else onPlayStation(station) },
                    )
                }
                EdRule(Modifier.padding(horizontal = EdSpace.screenX))
            }
        }
    }
}
