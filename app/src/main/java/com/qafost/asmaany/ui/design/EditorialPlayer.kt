package com.qafost.asmaany.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState
import com.qafost.asmaany.ui.formatDuration

/**
 * صفحة المشغّل — ترتيب واضح من فوق لتحت:
 * شريط علوي · الغلاف · الاسم والفنان · التقدم والوقت · التحكم الأساسي · أدوات تحت.
 * مسافات متساوية (٢٠) بين الكتل، والتحكم كتلة واحدة في النص.
 */
@Composable
fun EditorialPlayer(
    state: NowPlayingState,
    song: Song?,
    isFavorite: Boolean,
    onSleepTimer: (Int?) -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenOptions: () -> Unit,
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
    val progress = if (state.durationMs > 0) {
        (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    EdMood() {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = EdSpace.screenX),
        ) {
            // ── شريط علوي ────────────────────────────────
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EdIcon(EdIcons.ChevronDown, "رجوع", tint = ed.inkDim, size = 24.dp, onClick = onClose)
                Text(
                    text = "بيتشغّل دلوقتي",
                    style = EdType.caps,
                    color = ed.inkFaint,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                EdIcon(EdIcons.Sliders, "خيارات الأغنية", tint = ed.inkDim, size = 22.dp, onClick = onOpenOptions)
            }

            Spacer(Modifier.height(16.dp))

            // ── الغلاف ──────────────────────────────────
            EdCover(
                songId = state.artworkSongId,
                seed = state.title,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                corner = 20.dp,
            )

            Spacer(Modifier.height(20.dp))

            // ── الاسم والفنان ───────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = state.title.ifBlank { "مفيش حاجة شغالة" },
                        style = EdType.h1,
                        color = ed.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (state.isRadio) "بث مباشر" else state.subtitle,
                        style = EdType.body,
                        color = ed.inkDim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                EdIcon(
                    icon = EdIcons.Heart,
                    contentDescription = "مفضلة",
                    tint = if (isFavorite) ed.blue else ed.inkFaint,
                    size = 22.dp,
                    onClick = onToggleFavorite,
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── التقدم والوقت ───────────────────────────
            EdProgress(
                progress = progress,
                onSeek = { fraction -> onSeek((fraction * state.durationMs).toLong()) },
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatDuration(state.durationMs), style = EdType.time, color = ed.inkFaint)
                Text(formatDuration(state.positionMs), style = EdType.time, color = ed.inkFaint)
            }

            Spacer(Modifier.height(22.dp))

            // ── التحكم الأساسي ──────────────────────────
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                EdIcon(
                    icon = EdIcons.Shuffle,
                    contentDescription = "عشوائي",
                    tint = if (state.shuffle) ed.blue else ed.inkFaint,
                    size = 22.dp,
                    onClick = onShuffle,
                )
                EdIcon(
                    icon = EdIcons.Previous,
                    contentDescription = "السابق",
                    tint = ed.ink,
                    size = 30.dp,
                    onClick = onPrevious,
                )
                EdPlayButton(
                    isPlaying = state.isPlaying,
                    onClick = onToggle,
                    size = 72.dp,
                )
                EdIcon(
                    icon = EdIcons.Next,
                    contentDescription = "التالي",
                    tint = ed.ink,
                    size = 30.dp,
                    onClick = onNext,
                )
                EdIcon(
                    icon = EdIcons.Repeat,
                    contentDescription = "تكرار",
                    tint = if (state.repeatMode != 0) ed.blue else ed.inkFaint,
                    size = 22.dp,
                    onClick = onRepeat,
                )
            }

            Spacer(Modifier.height(26.dp))

            // ── أدوات تحت: كلمات · قايمة · مؤقت · صوت ──
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ToolTile(EdIcons.Lyrics, "الكلمات", Modifier.weight(1f), onOpenLyrics)
                ToolTile(EdIcons.Vinyl, "القايمة", Modifier.weight(1f), onOpenQueue)
                ToolTile(EdIcons.Clock, "مؤقت", Modifier.weight(1f), onOpenSleepTimer)
                ToolTile(EdIcons.Wave, "صوتي", Modifier.weight(1f), onVoice)
            }

            if (voiceHint != null) {
                Text(
                    text = voiceHint,
                    style = EdType.meta,
                    color = ed.inkDim,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            Spacer(Modifier.weight(1f))
        }
    }
}

/** مربع أداة صغير: أيقونة فوق واسم تحت — كل الأربعة بنفس المقاس. */
@Composable
private fun ToolTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val ed = LocalEd.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ed.pill)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EdIcon(icon, label, tint = ed.inkDim, size = 20.dp)
        Spacer(Modifier.height(6.dp))
        Text(label, style = EdType.caps, color = ed.inkDim)
    }
}
