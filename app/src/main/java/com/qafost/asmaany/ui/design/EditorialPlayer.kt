package com.qafost.asmaany.ui.design

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState
import com.qafost.asmaany.ui.formatDuration
import com.qafost.asmaany.ui.rememberArtColors
import kotlin.math.min

/**
 * المشغل التحريري: الغلاف هو البطل وبياخد كل المساحة المتاحة،
 * والتحكم كتلة واحدة تحت — مفيش فراغ ميت.
 */
@Composable
fun EditorialPlayer(
    state: NowPlayingState,
    song: Song?,
    isFavorite: Boolean,
    onSleepTimer: (Int?) -> Unit,
    onVoice: () -> Unit,
    voiceHint: String?,
    onToggleFavorite: () -> Unit,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
) {
    val ed = LocalEd.current
    val artColors = rememberArtColors(state.artworkSongId, state.title)
    var showTimer by remember { mutableStateOf(false) }
    var lyricsOpen by remember { mutableStateOf(false) }
    val progress = if (state.durationMs > 0) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    EdMood(artColors) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = EdSpace.screenX),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EdIcon(EdIcons.ChevronDown, "رجوع", tint = ed.inkDim, size = 24.dp, onClick = onClose)
                Spacer(Modifier.weight(1f))
                EdIcon(
                    icon = EdIcons.Lyrics,
                    contentDescription = "الكلمات",
                    tint = if (lyricsOpen) ed.blue else ed.inkDim,
                    size = 22.dp,
                    onClick = { lyricsOpen = !lyricsOpen },
                )
                Spacer(Modifier.width(22.dp))
                EdIcon(
                    icon = EdIcons.Heart,
                    contentDescription = "مفضلة",
                    tint = if (isFavorite) ed.copperInk else ed.inkDim,
                    size = 22.dp,
                    onClick = onToggleFavorite,
                )
                Spacer(Modifier.width(22.dp))
                EdIcon(
                    icon = EdIcons.Shuffle,
                    contentDescription = "عشوائي",
                    tint = if (state.shuffle) ed.copperInk else ed.inkDim,
                    size = 22.dp,
                    onClick = onShuffle,
                )
            }

            if (lyricsOpen) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EdCover(
                        songId = state.artworkSongId,
                        seed = state.title,
                        modifier = Modifier.size(132.dp),
                        corner = 20.dp,
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = state.title.ifBlank { "مفيش حاجة شغالة" },
                            style = EdType.h3,
                            color = ed.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (state.subtitle.isNotBlank()) {
                            Text(
                                text = state.subtitle,
                                style = EdType.meta,
                                color = ed.inkDim,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    EdNowBadge(if (state.isRadio) "بث مباشر" else "قيد التشغيل")
                }
                LyricsPanel(
                    song = song,
                    positionMs = state.positionMs,
                    onClose = { lyricsOpen = false },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            } else {
            // الغلاف مربع بعرض الشاشة — نفس شكل أغلفة الألبومات، مفيش تمديد ولا تشويه
            EdCover(
                songId = state.artworkSongId,
                seed = state.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(top = 6.dp),
                corner = 20.dp,
            )

            // حقائق سريعة تحت الغلاف: المدة ونوع المصدر وزر «التالي في القايمة»
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                EdCaps(
                    listOf(
                        if (state.durationMs > 0) formatDuration(state.durationMs) else "بث مباشر",
                        if (state.isRadio) "راديو" else "من تليفونك",
                    ).joinToString(" · "),
                    color = ed.inkFaint,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        EdCaps("التالي", color = ed.copperInk)
                        if (state.nextTitle.isNotBlank()) {
                            Text(
                                text = state.nextTitle,
                                style = EdType.meta,
                                color = ed.inkDim,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    EdIcon(
                        icon = EdIcons.Next,
                        contentDescription = "التالي في القايمة",
                        tint = ed.copperInk,
                        size = 15.dp,
                        onClick = onNext,
                    )
                }
            }

            Spacer(Modifier.weight(0.78f))

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = state.title.ifBlank { "مفيش حاجة شغالة" },
                        style = EdType.h1,
                        color = ed.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (state.subtitle.isNotBlank()) {
                        Text(
                            text = state.subtitle,
                            style = EdType.body,
                            color = ed.inkDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 5.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                EdNowBadge(if (state.isRadio) "بث مباشر" else "قيد التشغيل")
            }

            EdWaveform(
                modifier = Modifier.padding(top = 14.dp),
                color = ed.copper,
                playing = state.isPlaying,
            )
            }

            if (!voiceHint.isNullOrBlank()) {
                Text(
                    text = voiceHint,
                    style = EdType.meta,
                    color = ed.copperInk,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            if (state.durationMs > 0) {
                EdProgress(
                    progress = progress,
                    modifier = Modifier.padding(top = 10.dp),
                    onSeek = { fraction -> onSeek((fraction * state.durationMs).toLong()) },
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatDuration(state.durationMs), style = EdType.time, color = ed.inkFaint)
                    Text(formatDuration(state.positionMs), style = EdType.time, color = ed.inkFaint)
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                EdIcon(EdIcons.Previous, "السابق", tint = ed.ink, size = 26.dp, onClick = onPrevious)
                EdPlayButton(isPlaying = state.isPlaying, onClick = onToggle, size = 72.dp)
                EdIcon(EdIcons.Next, "التالي", tint = ed.ink, size = 26.dp, onClick = onNext)
            }

            Spacer(Modifier.weight(1f))

            EdRule()

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextAction(repeatLabel(state.repeatMode), onRepeat, active = state.repeatMode != 0)
                TextAction(
                    label = if (state.sleepTimerEndsAt > 0L) "مؤقت شغال" else "مؤقت النوم",
                    onClick = { showTimer = true },
                )
                TextAction("أوامر صوتية", onVoice)
            }
        }
    }

    if (showTimer) {
        AlertDialog(
            onDismissRequest = { showTimer = false },
            containerColor = ed.bg,
            title = { Text("مؤقت النوم", style = EdType.h3, color = ed.ink) },
            text = {
                Column {
                    listOf(15, 30, 45, 60).forEach { minutes ->
                        TextButton(onClick = {
                            onSleepTimer(minutes)
                            showTimer = false
                        }) {
                            Text("$minutes دقيقة", style = EdType.title, color = ed.copperInk)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSleepTimer(null)
                    showTimer = false
                }) {
                    Text("إلغاء المؤقت", style = EdType.title, color = ed.ink)
                }
            },
        )
    }
}

@Composable
private fun TextAction(label: String, onClick: () -> Unit, active: Boolean = false) {
    val ed = LocalEd.current
    Text(
        text = label,
        style = EdType.meta,
        color = if (active) ed.copperInk else ed.inkDim,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
    )
}

private fun repeatLabel(mode: Int): String = when (mode) {
    1 -> "تكرار: الكل"
    2 -> "تكرار: واحدة"
    else -> "تكرار: مقفول"
}
