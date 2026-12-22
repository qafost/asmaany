package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.data.suggestFromFileName
import com.qafost.asmaany.ui.design.EdCaps
import com.qafost.asmaany.ui.design.EdCover
import com.qafost.asmaany.ui.design.EdEmpty
import com.qafost.asmaany.ui.design.EdPage
import com.qafost.asmaany.ui.design.EdRule
import com.qafost.asmaany.ui.design.EdSpace
import com.qafost.asmaany.ui.design.EdType
import com.qafost.asmaany.ui.design.LocalEd

/**
 * ضبط الميتاداتا: الأغاني اللي الفنان أو الألبوم فيها ناقص، مع اقتراح من اسم الملف.
 * التعديل بيتخزن على الجهاز وبيتطبّق وقت قراءة المكتبة — مش بنلمس ملفات الأغاني.
 */
@Composable
fun MetadataFixScreen(
    songs: List<Song>,
    fixedIds: Set<Long>,
    onBack: () -> Unit,
    onSave: (Song, String, String, String) -> Unit,
    onReset: (Song) -> Unit,
) {
    val ed = LocalEd.current
    var editing by remember { mutableStateOf<Song?>(null) }
    var query by remember { mutableStateOf("") }
    val current = editing

    if (current != null) {
        FixSongPage(
            song = current,
            onBack = { editing = null },
            onSave = { title, artist, album ->
                onSave(current, title, artist, album)
                editing = null
            },
        )
        return
    }

    val shown = remember(songs, query) {
        if (query.isBlank()) {
            songs
        } else {
            val q = query.trim()
            songs.filter {
                it.displayTitle.contains(q, true) || it.displayArtist.contains(q, true) || it.displayAlbum.contains(q, true)
            }
        }
    }
    val needFix = shown.count { it.id !in fixedIds && (it.artist.isBlank() || it.displayArtist == "فنان غير معروف" || it.title.isBlank()) }

    EdPage(
        title = "ضبط المكتبة",
        onBack = onBack,
        trailing = {
            EdCaps("$needFix ناقصة", color = ed.inkFaint)
        },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = EdSpace.screenX, vertical = 10.dp),
        ) {
            TextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("دوّر على أغنية", style = EdType.meta, color = ed.inkFaint) },
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = ed.pill,
                    unfocusedContainerColor = ed.pill,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = ed.ink,
                    unfocusedTextColor = ed.ink,
                    cursorColor = ed.blue,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        EdRule()

        if (shown.isEmpty()) {
            EdEmpty(
                title = "مفيش نتايج",
                hint = "جرّب اسم تاني.",
                modifier = Modifier.padding(horizontal = EdSpace.screenX),
            )
            return@EdPage
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 172.dp),
        ) {
            items(shown, key = { it.id }) { song ->
                val edited = song.id in fixedIds
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = EdSpace.screenX, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EdCover(
                        songId = song.id,
                        seed = song.displayAlbum,
                        modifier = Modifier.size(46.dp),
                        iconSize = 15.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            song.displayTitle,
                            style = EdType.title,
                            color = ed.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "الفنان: ${song.displayArtist} · الألبوم: ${song.displayAlbum}",
                            style = EdType.meta,
                            color = ed.inkDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "اضبط",
                            style = EdType.meta,
                            color = ed.copperInk,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(ed.blue.copy(alpha = 0.14f))
                                .clickable { editing = song }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                        )
                        if (edited) {
                            Text(
                                "رجّع الأصلي",
                                style = EdType.meta,
                                color = ed.inkFaint,
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .clickable { onReset(song) },
                            )
                        }
                    }
                }
                EdRule()
            }
        }
    }
}

/** صفحة تعديل أغنية واحدة: ثلاثة حقول وزر حفظ. */
@Composable
private fun FixSongPage(
    song: Song,
    onBack: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    val ed = LocalEd.current
    val suggestion = remember(song.id) { suggestFromFileName(song.title.ifBlank { "بدون اسم" }) }
    var title by remember(song.id) { mutableStateOf(song.title) }
    var artist by remember(song.id) { mutableStateOf(suggestion.first.ifBlank { song.artist }) }
    var album by remember(song.id) { mutableStateOf(song.album) }

    EdPage(title = "ضبط الأغنية", onBack = onBack) {
        Column(Modifier.fillMaxSize().padding(horizontal = EdSpace.screenX)) {
            Text(
                text = song.displayTitle,
                style = EdType.h3,
                color = ed.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 18.dp),
            )
            EdCaps(
                "من ملف: ${song.title}",
                Modifier.padding(top = 6.dp, bottom = 18.dp),
            )

            FixField("العنوان", title) { title = it }
            Spacer(Modifier.height(14.dp))
            FixField("الفنان", artist) { artist = it }
            Spacer(Modifier.height(14.dp))
            FixField("الألبوم", album) { album = it }

            Spacer(Modifier.height(22.dp))
            Text(
                text = "احفظ التعديل",
                style = EdType.title,
                color = ed.blueOn,
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(ed.blue)
                    .clickable { onSave(title, artist, album) }
                    .padding(horizontal = 22.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun FixField(label: String, value: String, onChange: (String) -> Unit) {
    val ed = LocalEd.current
    Column {
        EdCaps(label, Modifier.padding(bottom = 6.dp))
        TextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = ed.pill,
                unfocusedContainerColor = ed.pill,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = ed.ink,
                unfocusedTextColor = ed.ink,
                cursorColor = ed.blue,
            ),
        )
    }
}
