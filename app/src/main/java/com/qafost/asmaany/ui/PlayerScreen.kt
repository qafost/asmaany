package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.player.NowPlayingState

@Composable
fun PlayerScreen(
    state: NowPlayingState,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
) {
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val progress = when {
        dragFraction != null -> dragFraction!!
        state.durationMs > 0L -> (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF16141B), Ink)),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "قفل المشغّل",
                    onClick = onClose,
                    size = 40.dp,
                    background = Color.White.copy(alpha = 0.06f),
                    iconSize = 24.dp,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (state.isRadio) "بث مباشر" else "بيتشغّل الآن",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.isRadio) Accent else TextTertiary,
                )
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.size(40.dp))
            }

            Spacer(Modifier.height(14.dp))

            Artwork(
                songId = state.artworkSongId,
                seed = state.title,
                modifier = Modifier.fillMaxWidth().height(340.dp),
                shape = RoundedCornerShape(26.dp),
                iconSize = 64.dp,
            )

            Spacer(Modifier.height(26.dp))

            Text(
                text = state.title,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = state.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(14.dp))

            if (!state.isRadio) {
                Slider(
                    value = progress,
                    onValueChange = { dragFraction = it },
                    onValueChangeFinished = {
                        val fraction = dragFraction
                        if (fraction != null && state.durationMs > 0L) {
                            onSeek((fraction * state.durationMs).toLong())
                        }
                        dragFraction = null
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Accent,
                        activeTrackColor = Accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.14f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        text = formatDuration((progress * state.durationMs).toLong()),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = formatDuration(state.durationMs),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            } else {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(7.dp).background(Accent, RoundedCornerShape(50)))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "شغال على الهوا من القاهرة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Accent,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                RoundIconButton(
                    icon = Icons.Rounded.Shuffle,
                    contentDescription = "عشوائي",
                    onClick = onShuffle,
                    size = 42.dp,
                    background = Color.Transparent,
                    tint = if (state.shuffle) Accent else TextSecondary,
                    iconSize = 22.dp,
                )
                RoundIconButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = "السابق",
                    onClick = onPrevious,
                    size = 56.dp,
                    background = Color.White.copy(alpha = 0.06f),
                    iconSize = 28.dp,
                )
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(Accent, RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center,
                ) {
                    RoundIconButton(
                        icon = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل",
                        onClick = onToggle,
                        size = 76.dp,
                        background = Color.Transparent,
                        tint = Ink,
                        iconSize = 36.dp,
                    )
                }
                RoundIconButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = "التالي",
                    onClick = onNext,
                    size = 56.dp,
                    background = Color.White.copy(alpha = 0.06f),
                    iconSize = 28.dp,
                )
                RoundIconButton(
                    icon = if (state.repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "تكرار",
                    onClick = onRepeat,
                    size = 42.dp,
                    background = Color.Transparent,
                    tint = if (state.repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF) Accent else TextSecondary,
                    iconSize = 22.dp,
                )
            }
        }
    }
}
