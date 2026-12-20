package com.qafost.asmaany.ui

import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.ListMusic
import com.composables.icons.lucide.Mic
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Repeat
import com.composables.icons.lucide.Repeat1
import com.composables.icons.lucide.Shuffle
import com.composables.icons.lucide.SkipBack
import com.composables.icons.lucide.SkipForward
import com.composables.icons.lucide.Timer
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.player.NowPlayingState

/**
 * شاشة التشغيل بنمطين من نفس اللغة البصرية:
 * - دايري: الغلاف دايرة كبيرة في النص (المرجع الأول).
 * - كارت: غلاف مربع + كارت مدوّر فيه التحكم (المرجع التاني).
 * الضغط على الغلاف بينقل بينهم.
 */
@Composable
fun PlayerScreen(
    state: NowPlayingState,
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
    var cardLayout by remember { mutableStateOf(false) }
    var showTimer by remember { mutableStateOf(false) }
    val colors = rememberArtColors(state.artworkSongId, state.title)

    GradientBackdrop(primary = colors.first, secondary = colors.second) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleIconButton(
                    icon = Lucide.ChevronDown,
                    contentDescription = "قفل المشغّل",
                    onClick = onClose,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (state.isRadio) "بث مباشر" else "بيتشغّل الآن",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    color = TextSecondary,
                )
                Spacer(Modifier.weight(1f))
                CircleIconButton(
                    icon = Lucide.Mic,
                    contentDescription = "تشغيل بالصوت",
                    onClick = onVoice,
                    size = 40.dp,
                    background = SoftButton,
                    tint = Accent,
                    iconSize = 19.dp,
                )
                Spacer(Modifier.width(8.dp))
                CircleIconButton(
                    icon = if (isFavorite) Lucide.Heart else Lucide.Heart,
                    contentDescription = "المفضلة",
                    onClick = onToggleFavorite,
                    tint = if (isFavorite) Accent else TextPrimary,
                )
            }

            if (cardLayout) {
                CardLayout(
                    state = state,
                    onToggle = onToggle,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onSeek = onSeek,
                    onShuffle = onShuffle,
                    onRepeat = onRepeat,
                    onTapArt = { cardLayout = false },
                )
            } else {
                CircleLayout(
                    state = state,
                    onToggle = onToggle,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onSeek = onSeek,
                    onShuffle = onShuffle,
                    onOpenTimer = { showTimer = true },
                    onTapArt = { cardLayout = true },
                    voiceHint = voiceHint,
                )
            }
        }

        if (showTimer) {
            SleepTimerDialog(
                active = state.sleepTimerEndsAt > 0L,
                remainingMinutes = (((state.sleepTimerEndsAt - System.currentTimeMillis()) / 60000L).toInt()).coerceAtLeast(0),
                onDismiss = { showTimer = false },
                onPick = { minutes ->
                    onSleepTimer(minutes)
                    showTimer = false
                },
            )
        }
    }
}

@Composable
private fun SleepTimerDialog(
    active: Boolean,
    remainingMinutes: Int,
    onDismiss: () -> Unit,
    onPick: (Int?) -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Card,
        title = { Text("مؤقت النوم", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text(
                    text = if (active) "هيقف التشغيل بعد $remainingMinutes دقيقة." else "اختار بعد قد إيه يقف التشغيل.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 15, 30, 60).forEach { minutes ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CardSoft)
                                .clickable { onPick(minutes) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Text("$minutes د", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { onPick(null) }) {
                Text(if (active) "إلغاء المؤقت" else "قفل", color = Accent)
            }
        },
    )
}

@Composable
private fun CircleLayout(
    state: NowPlayingState,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onOpenTimer: () -> Unit,
    onTapArt: () -> Unit,
    voiceHint: String?,
) {
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Artwork(
                songId = state.artworkSongId,
                seed = state.title,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1f)
                    .clickable(onClick = onTapArt),
                shape = CircleShape,
                iconSize = 60.dp,
            )
        }
        Spacer(Modifier.height(28.dp))
        Text(
            text = state.title,
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = state.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = voiceHint ?: if (state.isRadio) "بث مباشر من القاهرة" else "من مكتبتك على تليفونك",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextTertiary,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.weight(0.5f))

        if (state.isRadio) {
            LiveNowCard(state = state)
            Spacer(Modifier.height(14.dp))
        }

        if (!state.isRadio) {
            SeekRow(state = state, onSeek = onSeek)
        }
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CircleIconButton(
                icon = Lucide.Shuffle,
                contentDescription = "عشوائي",
                onClick = onShuffle,
                size = 42.dp,
                background = Color.Transparent,
                tint = if (state.shuffle) Accent else TextSecondary,
            )
            CircleIconButton(
                icon = Lucide.SkipBack,
                contentDescription = "السابق",
                onClick = onPrevious,
                size = 52.dp,
                background = SoftButton,
                iconSize = 24.dp,
            )
            AccentPlayButton(isPlaying = state.isPlaying, onClick = onToggle, size = 68.dp, iconSize = 30.dp)
            CircleIconButton(
                icon = Lucide.SkipForward,
                contentDescription = "التالي",
                onClick = onNext,
                size = 52.dp,
                background = SoftButton,
                iconSize = 24.dp,
            )
            CircleIconButton(
                icon = Lucide.Timer,
                contentDescription = "مؤقت النوم",
                onClick = onOpenTimer,
                size = 42.dp,
                background = Color.Transparent,
                tint = if (state.sleepTimerEndsAt > 0L) Accent else TextSecondary,
            )
        }
        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun CardLayout(
    state: NowPlayingState,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onTapArt: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(14.dp))
        Artwork(
            songId = state.artworkSongId,
            seed = state.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clickable(onClick = onTapArt),
            shape = RoundedCornerShape(26.dp),
            iconSize = 56.dp,
        )
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Card)
                .padding(horizontal = 18.dp, vertical = 18.dp),
        ) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = state.subtitle,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            if (!state.isRadio) {
                SeekRow(state = state, onSeek = onSeek, compact = true)
                Spacer(Modifier.height(10.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CircleIconButton(
                    icon = Lucide.Shuffle,
                    contentDescription = "عشوائي",
                    onClick = onShuffle,
                    size = 40.dp,
                    background = Color.Transparent,
                    tint = if (state.shuffle) Accent else TextSecondary,
                )
                CircleIconButton(
                    icon = Lucide.SkipBack,
                    contentDescription = "السابق",
                    onClick = onPrevious,
                    size = 46.dp,
                    background = SoftButton,
                    iconSize = 22.dp,
                )
                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .height(52.dp)
                        .clip(CircleShape)
                        .background(Accent)
                        .clickable(onClick = onToggle),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Lucide.Pause else Lucide.Play,
                        contentDescription = "تشغيل",
                        tint = Ink,
                        modifier = Modifier.size(26.dp),
                    )
                }
                CircleIconButton(
                    icon = Lucide.SkipForward,
                    contentDescription = "التالي",
                    onClick = onNext,
                    size = 46.dp,
                    background = SoftButton,
                    iconSize = 22.dp,
                )
                CircleIconButton(
                    icon = if (state.repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) Lucide.Repeat1 else Lucide.Repeat,
                    contentDescription = "تكرار",
                    onClick = onRepeat,
                    size = 40.dp,
                    background = Color.Transparent,
                    tint = if (state.repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF) Accent else TextSecondary,
                )
            }
        }

        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(Card)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "الكلمات",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Lucide.ListMusic,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun SeekRow(state: NowPlayingState, onSeek: (Long) -> Unit, compact: Boolean = false) {
    var dragFraction by remember { mutableFloatStateOf(-1f) }
    val duration = state.durationMs.coerceAtLeast(1L)
    val baseProgress = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val progress = if (dragFraction >= 0f) dragFraction else baseProgress
    val remaining = (duration - (progress * duration).toLong()).coerceAtLeast(0L)

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = formatDuration((progress * duration).toLong()),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = TextSecondary,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "-${formatDuration(remaining)}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = TextSecondary,
        )
    }
    Spacer(Modifier.height(if (compact) 6.dp else 8.dp))
    ThinSeekBar(
        progress = progress,
        onDrag = { fraction -> dragFraction = fraction },
        onDragEnd = { fraction ->
            onSeek((fraction * duration).toLong())
            dragFraction = -1f
        },
    )
}

@Composable
private fun ThinSeekBar(
    progress: Float,
    onDrag: (Float) -> Unit,
    onDragEnd: (Float) -> Unit,
) {
    val accentColor = Accent
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = { onDragEnd(lastFraction) },
                ) { change, _ ->
                    val raw = change.position.x / size.width.toFloat()
                    lastFraction = (if (rtl) 1f - raw else raw).coerceIn(0f, 1f)
                    onDrag(lastFraction)
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val centerY = size.height / 2f
            val trackHeight = 3.dp.toPx()
            val dotRadius = 5.dp.toPx()
            drawRoundRect(
                color = Color.White.copy(alpha = 0.16f),
                topLeft = Offset(0f, centerY - trackHeight / 2f),
                size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight),
            )
            val filled = size.width * progress.coerceIn(0f, 1f)
            // في RTL التقدّم يبدأ من اليمين زي اتجاه القراءة
            val fillLeft = if (rtl) size.width - filled else 0f
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(fillLeft, centerY - trackHeight / 2f),
                size = androidx.compose.ui.geometry.Size(filled, trackHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight),
            )
            val dotX = if (rtl) size.width - filled else filled
            drawCircle(color = accentColor, radius = dotRadius, center = Offset(dotX, centerY))
        }
    }
}

private var lastFraction = 0f


/** كارت «بيتشغّل الآن» بيملا الفراغ في وضع الراديو بمعلومة مفيدة. */
@Composable
private fun LiveNowCard(state: NowPlayingState) {
    val pulse = rememberInfiniteTransition(label = "live")
    val alpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "liveAlpha",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 26.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Card)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF4D4F).copy(alpha = alpha)),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("بيتشغّل الآن", style = MaterialTheme.typography.titleMedium)
            Text(
                text = state.subtitle.ifBlank { "بث مباشر" },
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
