package com.qafost.asmaany.ui.design

import androidx.compose.foundation.Image
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.player.NowPlayingState
import com.qafost.asmaany.ui.Artwork
import com.qafost.asmaany.ui.formatDuration

/** خط فاصل رفيع — الأداة الوحيدة للفصل بين الأقسام. */
@Composable
fun EdRule(modifier: Modifier = Modifier, strong: Boolean = false) {
    val ed = LocalEd.current
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(if (strong) ed.ruleStrong else ed.rule),
    )
}

/** عنوان صغير بحروف متباعدة — النحاسي المقروء. */
@Composable
fun EdCaps(text: String, modifier: Modifier = Modifier, color: Color? = null) {
    val ed = LocalEd.current
    Text(
        text = text,
        style = EdType.caps,
        color = color ?: ed.copperInk,
        modifier = modifier,
    )
}

/** عنوان قسم + خط فاصل فوقه، وبادئة اختيارية على الطرف التاني. */
@Composable
fun EdSection(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    onTrailing: (() -> Unit)? = null,
) {
    val ed = LocalEd.current
    Column(modifier.fillMaxWidth()) {
        EdRule()
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 15.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EdCaps(title, Modifier.weight(1f), color = ed.inkFaint)
            if (trailing != null) {
                Text(
                    text = trailing,
                    style = EdType.meta,
                    color = ed.copperInk,
                    modifier = if (onTrailing != null) Modifier.clickable(onClick = onTrailing) else Modifier,
                )
            }
        }
    }
}

/**
 * غلاف مربّع بحواف صغيرة. لو مفيش صورة حقيقية، Artwork بيرسم بديل
 * من أول حرف واسم الأغنية — مفيش ألوان عشوائية.
 */
@Composable
fun EdCover(
    songId: Long?,
    seed: String,
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    iconSize: Dp = 22.dp,
) {
    val shape = RoundedCornerShape(corner)
    Artwork(
        songId = songId,
        seed = seed,
        modifier = modifier.clip(shape),
        shape = shape,
        iconSize = iconSize,
        showIcon = songId == null,
    )
}

/**
 * صف أغنية تحريري: رقم، اسم، فنان، والمدة على الطرف.
 * الأرقام والمدة بنفس العمود الثابت عشان القايمة تفضل مصطفّة.
 */
@Composable
fun EdTrackRow(
    index: Int?,
    title: String,
    subtitle: String?,
    durationMs: Long,
    modifier: Modifier = Modifier,
    playing: Boolean = false,
    coverSongId: Long? = null,
    onClick: () -> Unit,
) {
    val ed = LocalEd.current
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (index != null) {
            Text(
                text = index.toString().padStart(2, '0'),
                style = EdType.time,
                color = if (playing) ed.copperInk else ed.inkFaint,
                modifier = Modifier.width(24.dp),
            )
            Spacer(Modifier.width(10.dp))
        }
        if (coverSongId != null) {
            EdCover(
                songId = coverSongId,
                seed = title,
                modifier = Modifier.size(40.dp),
                corner = 20.dp,
                iconSize = 14.dp,
            )
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = EdType.title,
                color = if (playing) ed.copperInk else ed.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = EdType.meta,
                    color = ed.inkDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (durationMs > 0) {
            Spacer(Modifier.width(10.dp))
            Text(text = formatDuration(durationMs), style = EdType.time, color = ed.inkDim)
        }
    }
    EdRule()
}

/** شريط تقدم رفيع 2dp بنقطة نحاسية، بيلف من اليمين للشمال في العربي. */
@Composable
fun EdProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    onSeek: ((Float) -> Unit)? = null,
) {
    val ed = LocalEd.current
    var dragging by remember { mutableStateOf(false) }
    // القيمة اللي بتتقرأ من صبعه — مش من المشغّل — عشان مفيش رجوع لورا أثناء السحب.
    var dragValue by remember { mutableFloatStateOf(0f) }
    val shown = (if (dragging) dragValue else progress).coerceIn(0f, 1f)
    val thumb by animateDpAsState(if (dragging) 20.dp else 12.dp, label = "thumb")

    Box(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(onSeek) {
                if (onSeek == null) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    dragging = true
                    dragValue = (down.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    var moved = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.pressed) {
                            moved = moved || change.positionChanged()
                            dragValue = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            change.consume()
                        } else {
                            break
                        }
                    }
                    dragging = false
                    // القفزة بتحصل مرة واحدة بس لما يسيب الشريط.
                    if (moved) onSeek(dragValue)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(ed.progressTrack)) {
            Box(
                Modifier
                    .fillMaxWidth(shown)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(ed.progressFill),
            )
            if (dragging) {
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .size(thumb)
                        .clip(CircleShape)
                        .background(ed.progressFill),
                )
            }
        }
    }
}

/** زر أيقونة بسيط من غير دايرة ولا خلفية — تحريري. */
@Composable
fun EdIcon(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    val ed = LocalEd.current
    val m = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint ?: ed.inkDim,
        modifier = m.size(size),
    )
}

/** زر التشغيل: دايرة نحاسية مليانة، الأيقونة بلون الخلفية. */
@Composable
fun EdPlayButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
) {
    val ed = LocalEd.current
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(ed.blue)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isPlaying) EdIcons.Pause else EdIcons.Play,
            contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
            tint = ed.blueOn,
            modifier = Modifier.size(size * 0.42f),
        )
    }
}

/**
 * شريط الأغنية الشغالة فوق الشريط السفلي: خلفية صلبة، حواف مدورة ٨ من فوق،
 * ومسافة ٢٢ من الجناب. قابل للسحب لفوق لفتح صفحة المشغّل.
 */
@Composable
fun EdMiniPlayer(
    state: NowPlayingState,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ed = LocalEd.current
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp)
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .background(ed.miniBar),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EdCover(
                songId = state.artworkSongId,
                seed = state.title,
                modifier = Modifier.size(40.dp),
                corner = 4.dp,
                iconSize = 16.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    style = EdType.title,
                    color = ed.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (state.isRadio) "بث مباشر" else state.subtitle,
                    style = EdType.meta,
                    color = ed.inkDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            EdIcon(
                icon = if (state.isPlaying) EdIcons.Pause else EdIcons.Play,
                contentDescription = "تشغيل",
                tint = ed.ink,
                size = 22.dp,
                onClick = onToggle,
            )
            Spacer(Modifier.width(20.dp))
            EdIcon(
                icon = EdIcons.Next,
                contentDescription = "التالي",
                tint = ed.ink,
                size = 22.dp,
                onClick = onNext,
            )
        }
    }
}

private data class EdTab(val icon: ImageVector, val label: String)

private val edTabs = listOf(
    EdTab(EdIcons.Vinyl, "الرئيسية"),
    EdTab(EdIcons.Wave, "المكتبة"),
    EdTab(EdIcons.Lens, "دوّر"),
    EdTab(EdIcons.Broadcast, "راديو"),
)

/**
 * شريط التنقل السفلي: شريط كامل بعرض الشاشة، أسود صريح، ملزوق في آخر
 * الشاشة، بخط رمادي فاتح رفيع فوقه. مفيش حواف مدورة ولا ظل ولا بلور.
 * الأربعة أسماء ظاهرة دايماً، والمختار بس هو اللي بياخد الأزرق.
 */
@Composable
fun EdPillBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ed = LocalEd.current
    Box(
        modifier
            .fillMaxWidth()
            .background(ed.pillSolid),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ed.pillBorder),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(EdSpace.pillHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            edTabs.forEachIndexed { i, tab ->
                val active = i == selected
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(i) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (active) ed.blue else ed.inkFaint,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = tab.label,
                            style = EdType.caps.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (active) ed.blue else ed.inkDim,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

/** صف معلومات صغير: مفتاح نحاسي وقيمة. */
@Composable
fun EdFact(label: String, value: String, modifier: Modifier = Modifier) {
    val ed = LocalEd.current
    Column(modifier) {
        EdCaps(label, color = ed.inkFaint)
        Text(value, style = EdType.title, color = ed.ink, modifier = Modifier.padding(top = 3.dp))
    }
}

/** فاصل رأسي رفيع بين عناصر في صف. */
@Composable
fun EdDivider() {
    val ed = LocalEd.current
    Box(Modifier.width(1.dp).height(28.dp).background(ed.rule))
}

/** صف فارغ ودّي بدل شاشة بيضا. */
@Composable
fun EdEmpty(title: String, hint: String, modifier: Modifier = Modifier) {
    val ed = LocalEd.current
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title, style = EdType.h3, color = ed.ink)
        Text(hint, style = EdType.body, color = ed.inkDim)
    }
}

/** كتلة غلاف كبيرة مع اسم/فنان تحتها — تستخدم في الشبكات الأفقية. */
@Composable
fun EdCoverTile(
    songId: Long?,
    seed: String,
    title: String,
    subtitle: String?,
    size: Dp? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val ed = LocalEd.current
    val box = if (size != null) {
        Modifier.size(size)
    } else {
        Modifier.fillMaxWidth().aspectRatio(1f)
    }
    val base = if (size != null) Modifier.width(size) else Modifier.fillMaxWidth()
    Column(base.then(modifier).clickable(onClick = onClick)) {
        EdCover(songId = songId, seed = seed, modifier = box, corner = 20.dp)
        Text(
            text = title,
            style = EdType.title,
            color = ed.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 10.dp),
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = EdType.meta,
                color = ed.inkDim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** خلفية الشاشة التحريرية. */
@Composable
fun EdSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val ed = LocalEd.current
    Box(modifier.fillMaxSize().background(ed.bg)) { content() }
}
