package com.qafost.asmaany.ui.design

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.data.Lyrics
import com.qafost.asmaany.data.LyricsLoader
import com.qafost.asmaany.data.Song
import kotlinx.coroutines.launch

/**
 * هيكل صفحة كاملة: شريط علوي فيه رجوع + عنوان، وبعده المحتوى.
 * كل حاجة في التطبيق صفحة، مفيش بانل ولا شيت.
 */
@Composable
fun EdPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ed = LocalEd.current
    EdMood(Pair(ed.bgTop, ed.bgBottom)) {
        Column(modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EdIcon(EdIcons.Arrow, "رجوع", tint = ed.ink, size = 22.dp, onClick = onBack)
                Text(
                    text = title,
                    style = EdType.h3,
                    color = ed.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp),
                )
                trailing?.invoke()
            }
            EdRule()
            content()
        }
    }
}

/** صفحة الكلمات: غلاف صغير فوق، كلمات بتتسكرول مع الأغنية، وتحكم تحت. */
@Composable
fun LyricsPage(
    song: Song?,
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
) {
    val ed = LocalEd.current
    val context = LocalContext.current
    var lyrics by remember(song?.id) { mutableStateOf<Lyrics?>(null) }
    var adding by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(song?.id) {
        lyrics = if (song == null) Lyrics.Empty else LyricsLoader.load(context, song)
    }

    if (adding && song != null) {
        AddLyricsPage(
            song = song,
            onBack = { adding = false },
            onSaved = {
                adding = false
                lyrics = null
            },
        )
        LaunchedEffect(Unit) { lyrics = LyricsLoader.load(context, song) }
        return
    }

    EdPage(
        title = if (song != null) song.displayTitle else "الكلمات",
        onBack = onBack,
        trailing = {
            EdIcon(
                icon = EdIcons.Plus,
                contentDescription = "أضف كلمات",
                tint = ed.inkDim,
                size = 20.dp,
                onClick = { adding = true },
            )
        },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = EdSpace.screenX, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EdCover(
                songId = song?.id,
                seed = song?.displayTitle.orEmpty(),
                modifier = Modifier.size(96.dp),
                corner = 20.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = song?.displayTitle ?: "مفيش أغنية",
                    style = EdType.h3,
                    color = ed.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song?.displayArtist.orEmpty(),
                    style = EdType.meta,
                    color = ed.inkDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        val current = lyrics
        val active = current?.activeIndex(positionMs) ?: -1

        LaunchedEffect(active, current?.lines?.size) {
            if (active >= 0) runCatching { listState.animateScrollToItem((active - 2).coerceAtLeast(0)) }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                current == null -> Unit
                current.isEmpty -> Column(
                    Modifier.fillMaxSize().padding(horizontal = EdSpace.screenX),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("مفيش كلمات للأغنية دي", style = EdType.h3, color = ed.ink)
                    Text(
                        "تلزقها بنفسك أو تجيب ملف .lrc من جهازك، وهتتحفظ مع الأغنية.",
                        style = EdType.meta,
                        color = ed.inkDim,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier
                            .clickable { adding = true }
                            .background(ed.blue, androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Text("أضف كلمات", style = EdType.title, color = ed.blueOn)
                    }
                }
                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = EdSpace.screenX),
                ) {
                    itemsIndexed(current.lines) { index, line ->
                        val isActive = index == active
                        Text(
                            text = line.text,
                            style = if (isActive) EdType.h2.copy(fontSize = 23.sp) else EdType.body.copy(fontSize = 17.sp),
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isActive) ed.blue else ed.inkDim,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        )
                    }
                }
            }
        }

        Column(Modifier.padding(horizontal = EdSpace.screenX)) {
            EdProgress(
                progress = if (durationMs > 0) positionMs.toFloat() / durationMs.toFloat() else 0f,
                onSeek = { f -> if (durationMs > 0) onSeek((f * durationMs).toLong()) },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(com.qafost.asmaany.ui.formatDuration(durationMs), style = EdType.time, color = ed.inkFaint)
                Text(com.qafost.asmaany.ui.formatDuration(positionMs), style = EdType.time, color = ed.inkFaint)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                EdIcon(EdIcons.Previous, "السابق", tint = ed.ink, size = 26.dp, onClick = onPrevious)
                EdPlayButton(isPlaying = isPlaying, onClick = onToggle, size = 66.dp)
                EdIcon(EdIcons.Next, "التالي", tint = ed.ink, size = 26.dp, onClick = onNext)
            }
        }
    }
}

/** صفحة إضافة كلمات: مساحة كبيرة للزق أو اختيار ملف .lrc. */
@Composable
fun AddLyricsPage(
    song: Song,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val ed = LocalEd.current
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
            }.getOrNull()?.let { text ->
                draft = text
                picked = uri.lastPathSegment
            }
        }
    }

    EdPage(title = "أضف كلمات", onBack = onBack, trailing = {
        Text(
            text = "حفظ",
            style = EdType.title,
            color = if (draft.isBlank()) ed.inkFaint else ed.blue,
            modifier = Modifier
                .clickable(enabled = draft.isNotBlank()) {
                    LyricsLoader.save(context, song.id, draft)
                    scope.launch { onSaved() }
                }
                .padding(6.dp),
        )
    }) {
        Column(Modifier.fillMaxSize().padding(horizontal = EdSpace.screenX)) {
            Text(
                text = song.displayTitle,
                style = EdType.meta,
                color = ed.inkDim,
                modifier = Modifier.padding(top = 12.dp),
            )
            Row(
                Modifier
                    .padding(top = 12.dp)
                    .clickable { picker.launch(arrayOf("text/*", "application/octet-stream", "*/*")) }
                    .background(ed.pill, androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EdIcon(EdIcons.Plus, "ملف", tint = ed.blue, size = 16.dp)
                Spacer(Modifier.width(8.dp))
                Text(picked ?: "اختار ملف .lrc من الجهاز", style = EdType.meta, color = ed.ink)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 14.dp),
            ) {
                if (draft.isBlank()) {
                    Text(
                        "الصق الكلمات هنا… ولو عندك ملف .lrc فيه توقيتات، الكلمات هتتزامن مع الأغنية لوحدها.",
                        style = EdType.body,
                        color = ed.inkFaint,
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    textStyle = TextStyle(color = ed.ink, fontSize = 15.sp),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

/** صفحة مؤقت النوم. */
@Composable
fun SleepTimerPage(
    activeMinutes: Boolean,
    onPick: (Int?) -> Unit,
    onBack: () -> Unit,
) {
    val ed = LocalEd.current
    EdPage(title = "مؤقت النوم", onBack = onBack) {
        Column(Modifier.fillMaxWidth().padding(horizontal = EdSpace.screenX, vertical = 10.dp)) {
            Text(
                "الصوت هيقف لوحده بعد المدة اللي تختارها.",
                style = EdType.meta,
                color = ed.inkDim,
                modifier = Modifier.padding(bottom = 14.dp),
            )
            listOf(15, 30, 45, 60, 90).forEach { minutes ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onPick(minutes) }
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("$minutes دقيقة", style = EdType.h3, color = ed.ink, modifier = Modifier.weight(1f))
                    EdIcon(EdIcons.Next, "اختار", tint = ed.inkFaint, size = 16.dp)
                }
                EdRule()
            }
            if (activeMinutes) {
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(null) }.padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("إلغاء المؤقت", style = EdType.h3, color = ed.blue, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** صفحة قايمة جديدة. */
@Composable
fun NewPlaylistPage(
    onBack: () -> Unit,
    onCreate: (String) -> Unit,
) {
    val ed = LocalEd.current
    var name by remember { mutableStateOf("") }
    EdPage(title = "قايمة جديدة", onBack = onBack, trailing = {
        Text(
            text = "اعملها",
            style = EdType.title,
            color = if (name.isBlank()) ed.inkFaint else ed.blue,
            modifier = Modifier
                .clickable(enabled = name.isNotBlank()) { onCreate(name.trim()) }
                .padding(6.dp),
        )
    }) {
        Column(Modifier.fillMaxWidth().padding(horizontal = EdSpace.screenX, vertical = 16.dp)) {
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                textStyle = TextStyle(color = ed.ink, fontSize = 22.sp),
                modifier = Modifier.fillMaxWidth(),
            )
            EdRule(Modifier.padding(top = 12.dp))
            Text(
                "اسم القايمة — تقدر تغيّره بعدين.",
                style = EdType.meta,
                color = ed.inkFaint,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
    }
}
