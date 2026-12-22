package com.qafost.asmaany.ui

import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Music
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Shuffle
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafost.asmaany.AsmaanyApp
import com.qafost.asmaany.data.Album
import com.qafost.asmaany.data.Artist
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.player.NowPlayingState
import kotlin.math.abs

/**
 * غلاف الأغنية: الغلاف المخصّص، وإلا المدمج في الملف، وإلا **أيقونة التطبيق**
 * على خلفية هادية — مفيش حروف ولا مربعات ملونة.
 */
@Composable
fun Artwork(
    songId: Long?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    seed: String = "",
    iconSize: Dp = 24.dp,
    showIcon: Boolean = true,
) {
    val context = LocalContext.current
    val app = context.applicationContext as AsmaanyApp
    val palette = LocalPalette.current
    var bitmap by remember(songId) { mutableStateOf<Bitmap?>(null) }
    // أي تغيير في الأغلفة بيزوّد الرقم ده، فالغلاف بيتقرا تاني فورًا.
    val coverVersion by com.qafost.asmaany.data.ArtworkBus.version.collectAsState()

    LaunchedEffect(songId, coverVersion) {
        bitmap = if (songId != null) app.library.artworkById(songId) else null
    }

    val appIcon = remember {
        runCatching {
            val drawable = context.applicationInfo.loadIcon(context.packageManager)
            val size = 192
            val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(out)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
            out
        }.getOrNull()
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.surfaceAlt),
        contentAlignment = Alignment.Center,
    ) {
        val current = bitmap
        if (current != null) {
            Image(
                bitmap = current.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (appIcon != null) {
            Image(
                bitmap = appIcon.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(0.52f),
            )
        } else if (showIcon) {
            Icon(
                imageVector = Lucide.Music,
                contentDescription = null,
                tint = palette.textTertiary,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

private fun placeholderBrush(seed: String, isDark: Boolean): Brush {
    // ألوان مشتقة من الاسم: أفتح وأكتر تشبع في النهاري، وأغمق في الليلي
    val hue = (abs(seed.hashCode()) % 360).toFloat()
    val lightness = if (isDark) 0.4f else 0.64f
    val saturation = if (isDark) 0.42f else 0.55f
    val palettes = listOf(
        listOf(Color.hsl(hue, saturation, lightness), Color.hsl((hue + 28f) % 360f, saturation, lightness - 0.14f)),
        listOf(Color.hsl((hue + 40f) % 360f, saturation, lightness), Color.hsl((hue + 80f) % 360f, saturation, lightness - 0.16f)),
        listOf(Color.hsl((hue + 150f) % 360f, saturation, lightness), Color.hsl((hue + 190f) % 360f, saturation, lightness - 0.15f)),
        listOf(Color.hsl((hue + 220f) % 360f, saturation, lightness), Color.hsl((hue + 250f) % 360f, saturation, lightness - 0.14f)),
    )
    val palette = palettes[abs(seed.hashCode()) % palettes.size]
    return Brush.linearGradient(palette)
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, trailing: String? = null) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (trailing != null) {
            Text(text = trailing, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** زرار أيقونة داخل دايرة شفافة خفيفة — نفس لغة الصور المرجعية. */
@Composable
fun CircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    background: Color = SoftButton,
    tint: Color = TextPrimary,
    iconSize: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/** زرار التشغيل الكبير بلون الأكسنت. */
@Composable
fun AccentPlayButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 62.dp,
    iconSize: Dp = 28.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isPlaying) Lucide.Pause else Lucide.Play,
            contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
            tint = Ink,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** شيب فلترة. */
@Composable
fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Accent else Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
            color = if (selected) Ink else TextSecondary,
        )
    }
}

/** صف أغنية/ألبوم/فنان بنفس شكل المرجع: غلاف مدوّر، عنوان بولد، سطر باهت، وزرار تشغيل دايرة. */
@Composable
fun MediaRow(
    songId: Long?,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    seed: String = "",
    round: Boolean = false,
    artSize: Dp = 56.dp,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Artwork(
            songId = songId,
            seed = seed.ifBlank { title },
            modifier = Modifier.size(artSize),
            shape = if (round) CircleShape else RoundedCornerShape(14.dp),
            iconSize = 20.dp,
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = if (isCurrent) Accent else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isCurrent) Accent else SoftButton)
                .clickable(onClick = onPlay),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isCurrent && isPlaying) Lucide.Pause else Lucide.Play,
                contentDescription = "تشغيل",
                tint = if (isCurrent) Ink else TextPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun SongMediaRow(
    song: Song,
    nowPlaying: NowPlayingState,
    onClick: () -> Unit,
    onPlay: () -> Unit,
) {
    MediaRow(
        songId = song.id,
        title = song.displayTitle,
        subtitle = listOf(song.displayArtist, formatDuration(song.durationMs))
            .filter { it.isNotBlank() }
            .joinToString(" · "),
        onClick = onClick,
        onPlay = onPlay,
        isCurrent = nowPlaying.songId == song.id,
        isPlaying = nowPlaying.isPlaying,
        seed = song.displayAlbum,
    )
}

@Composable
fun AlbumCard(album: Album, onClick: () -> Unit) {
    Column(modifier = Modifier.width(150.dp).clickable(onClick = onClick)) {
        Artwork(
            songId = album.artSong?.id,
            seed = album.name,
            modifier = Modifier.size(150.dp),
            shape = RoundedCornerShape(20.dp),
            iconSize = 30.dp,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = album.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = album.artist,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ArtistBubble(artist: Artist, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(96.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Artwork(
            songId = artist.artSong?.id,
            seed = artist.name,
            modifier = Modifier.size(88.dp),
            shape = CircleShape,
            iconSize = 22.dp,
        )
        Spacer(Modifier.height(9.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** المشغّل الصغير: كبسولة عايمة فوق الشريط السفلي. */
@Composable
fun MiniPlayer(
    state: NowPlayingState,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(CircleShape)
            .background(Card.copy(alpha = 0.96f))
            .clickable(onClick = onOpen)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Artwork(
            songId = state.artworkSongId,
            seed = state.title,
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(11.dp),
            iconSize = 16.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (state.isRadio) "بث مباشر" else state.subtitle,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        CircleIconButton(
            icon = if (state.isPlaying) Lucide.Pause else Lucide.Play,
            contentDescription = "تشغيل",
            onClick = onToggle,
            size = 36.dp,
            background = Accent,
            tint = Ink,
            iconSize = 18.dp,
        )
        Spacer(Modifier.width(6.dp))
        CircleIconButton(
            icon = Lucide.Shuffle,
            contentDescription = "عشوائي",
            onClick = onNext,
            size = 34.dp,
            background = SoftButton,
            tint = TextSecondary,
            iconSize = 17.dp,
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Lucide.Music,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(88.dp).clip(CircleShape).background(SoftButton),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Accent)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 26.dp, vertical = 13.dp),
            ) {
                Text("$actionLabel", style = MaterialTheme.typography.titleMedium, color = Ink)
            }
        }
    }
}
