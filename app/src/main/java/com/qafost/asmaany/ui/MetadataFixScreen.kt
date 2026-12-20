package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.data.suggestFromFileName

/**
 * ضبط الميتاداتا: الأغاني اللي الفنان أو الألبوم فيها ناقص، مع اقتراح من اسم الملف.
 * التعديل بيتخزن على الجهاز وبيتطبّق وقت قراءة المكتبة — مش بنلمس ملفات الأغاني.
 */
@Composable
fun MetadataFixScreen(
    songs: List<Song>,
    onBack: () -> Unit,
    onSave: (Song, String, String, String) -> Unit,
) {
    var editing by remember { mutableStateOf<Song?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "رجوع",
                onClick = onBack,
                size = 40.dp,
                background = Color.White.copy(alpha = 0.07f),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("ضبط المكتبة", style = MaterialTheme.typography.titleLarge)
                Text("${songs.size} أغنية محتاجة ضبط", style = MaterialTheme.typography.labelSmall)
            }
        }

        if (songs.isEmpty()) {
            EmptyState(
                title = "المكتبة مضبوطة",
                subtitle = "كل أغنية عندها فنان وألبوم. مفيش حاجة محتاجة تصليح.",
                icon = Icons.Rounded.AutoFixHigh,
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                items(songs, key = { it.id }) { song ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Artwork(
                            songId = song.id,
                            seed = song.displayAlbum,
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            iconSize = 16.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                song.displayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "الفنان: ${song.displayArtist} · الألبوم: ${song.displayAlbum}",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Accent.copy(alpha = 0.16f))
                                .clickable { editing = song },
                        ) {
                            Text(
                                "اضبط",
                                style = MaterialTheme.typography.titleMedium,
                                color = Accent,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    val current = editing
    if (current != null) {
        val suggestion = suggestFromFileName(current.title.ifBlank { "بدون اسم" })
        var title by remember(current.id) { mutableStateOf(current.title) }
        var artist by remember(current.id) { mutableStateOf(suggestion.first.ifBlank { current.artist }) }
        var album by remember(current.id) { mutableStateOf(current.album) }

        AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = Card,
            title = { Text("ضبط الأغنية", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    FixField("العنوان", title) { title = it }
                    Spacer(Modifier.height(10.dp))
                    FixField("الفنان", artist) { artist = it }
                    Spacer(Modifier.height(10.dp))
                    FixField("الألبوم", album) { album = it }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSave(current, title, artist, album)
                    editing = null
                }) { Text("احفظ", color = Accent) }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text("إلغاء", color = TextSecondary) }
            },
        )
    }
}

@Composable
private fun FixField(label: String, value: String, onChange: (String) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(4.dp))
        TextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardSoft,
                unfocusedContainerColor = CardSoft,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            ),
        )
    }
}
