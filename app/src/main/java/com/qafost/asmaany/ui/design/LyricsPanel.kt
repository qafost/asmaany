package com.qafost.asmaany.ui.design

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.data.Lyrics
import com.qafost.asmaany.data.LyricsLoader
import com.qafost.asmaany.data.Song
import kotlinx.coroutines.launch

/**
 * بانل الكلمات جوه المشغل: الغلاف بيصغر فوق، والكلمات بتاخد الباقي.
 * لو الأغنية متزامنة، السطر الشغال بيتعلّم نحاسي والليستة بتتحرك معاها لوحدها.
 * كل الكلمات من الجهاز — تاج الملف أو .lrc جنبه أو اللي المستخدم كتبه.
 */
@Composable
fun LyricsPanel(
    song: Song?,
    positionMs: Long,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ed = LocalEd.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var lyrics by remember(song?.id) { mutableStateOf<Lyrics?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(song?.id) {
        lyrics = if (song == null) Lyrics.Empty else LyricsLoader.load(context, song)
    }

    val lrcPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && song != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
            }.getOrNull()?.let { text ->
                LyricsLoader.save(context, song.id, text)
                scope.launch {
                    lyrics = LyricsLoader.load(context, song)
                }
            }
        }
    }

    val current = lyrics
    val activeIndex = current?.activeIndex(positionMs) ?: -1

    LaunchedEffect(activeIndex, current?.lines?.size) {
        if (activeIndex >= 0) {
            runCatching { listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0)) }
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose,
            ),
    ) {
        when {
            current == null -> Unit
            current.isEmpty -> EmptyLyrics(onAdd = { draft = ""; showAdd = true })
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
            ) {
                itemsIndexed(current.lines) { index, line ->
                    val active = index == activeIndex
                    Text(
                        text = line.text,
                        style = if (active) EdType.h2.copy(fontSize = 23.sp) else EdType.body.copy(fontSize = 17.sp),
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            active -> ed.copperInk
                            else -> ed.inkDim
                        },
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 11.dp),
                    )
                }
            }
        }
    }

    if (showAdd && song != null) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = ed.bg,
            title = { Text("أضف كلمات", style = EdType.h3, color = ed.ink) },
            text = {
                Column {
                    Text(
                        "الصق الكلمات هنا، أو اختار ملف .lrc من الجهاز عشان تتزامن مع الأغنية.",
                        style = EdType.meta,
                        color = ed.inkDim,
                    )
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .height(160.dp),
                        textStyle = EdType.body,
                        placeholder = { Text("كلمات الأغنية…", style = EdType.body, color = ed.inkFaint) },
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { lrcPicker.launch(arrayOf("text/*", "application/octet-stream", "*/*")) }) {
                        Text("اختار ملف .lrc", style = EdType.title, color = ed.blue)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (draft.isNotBlank()) {
                        LyricsLoader.save(context, song.id, draft)
                        scope.launch { lyrics = LyricsLoader.load(context, song) }
                    }
                    showAdd = false
                }) {
                    Text("حفظ", style = EdType.title, color = ed.blue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) {
                    Text("إلغاء", style = EdType.title, color = ed.inkDim)
                }
            },
        )
    }
}

@Composable
private fun EmptyLyrics(onAdd: () -> Unit) {
    val ed = LocalEd.current
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("مفيش كلمات للأغنية دي", style = EdType.h3, color = ed.ink)
        Text(
            "تقدر تلزقها أو تجيب ملف .lrc من جهازك، وهتتحفظ مع الأغنية.",
            style = EdType.meta,
            color = ed.inkDim,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp),
        )
        Row(
            Modifier
                .padding(top = 16.dp)
                .clickable(onClick = onAdd)
                .background(ed.blue, androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("أضف كلمات", style = EdType.title, color = ed.blueOn)
        }
    }
}
