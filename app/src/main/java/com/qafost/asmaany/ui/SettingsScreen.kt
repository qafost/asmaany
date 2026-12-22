package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Moon
import com.composables.icons.lucide.Sparkles
import com.composables.icons.lucide.Sun
import com.composables.icons.lucide.TrendingUp
import com.qafost.asmaany.player.AudioFx
import com.qafost.asmaany.ui.design.EdCaps
import com.qafost.asmaany.ui.design.EdIcon
import com.qafost.asmaany.ui.design.EdIcons
import com.qafost.asmaany.ui.design.EdPage
import com.qafost.asmaany.ui.design.EdRule
import com.qafost.asmaany.ui.design.EdSpace
import com.qafost.asmaany.ui.design.EdType
import com.qafost.asmaany.ui.design.LocalEd
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * أرقام المكتبة اللي بتتعرض في الإعدادات. أي رقم مش معروف بيوصل هنا
 * بصفر/فاضي والواجهة بتكتب «—» بدل ما تخترع قيمة.
 */
data class LibraryCounters(
    val songs: Int = 0,
    val albums: Int = 0,
    val artists: Int = 0,
    val folders: Int = 0,
    val playlists: Int = 0,
    val favorites: Int = 0,
    val totalDurationMs: Long = 0L,
    val totalBytes: Long = 0L,
    val duplicateGroups: Int = 0,
    val lastAddedEpochSeconds: Long = 0L,
    val stations: Int = 0,
    val version: String = "",
)

/** صفحة الإعدادات: عدادات المكتبة، المظهر، الصوت، وأدوات المكتبة. */
@Composable
fun SettingsScreen(
    counters: LibraryCounters,
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
    onOpenMetadataFix: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenDuplicates: () -> Unit,
    onOpenDrive: () -> Unit,
    onBack: () -> Unit,
) {
    val ed = LocalEd.current
    var audioFxOn by remember { mutableStateOf(AudioFx.enabled.value) }
    var bassLevel by remember { mutableStateOf(AudioFx.bassStrength.value) }

    EdPage(title = "الإعدادات", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // ── عدادات المكتبة ──────────────────────────────
            EdCaps(
                "مكتبتك في أرقام",
                Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 16.dp, bottom = 10.dp),
            )
            val cards = listOf(
                counters.songs.toString() to "أغنية",
                counters.albums.toString() to "ألبوم",
                counters.artists.toString() to "فنان",
                counters.folders.toString() to "فولدر",
                counters.playlists.toString() to "قايمة",
                counters.favorites.toString() to "في المفضلة",
                durationLabel(counters.totalDurationMs) to "مدة المكتبة",
                sizeLabel(counters.totalBytes) to "حجم المكتبة",
                counters.duplicateGroups.toString() to "مجموعة مكررة",
                dateLabel(counters.lastAddedEpochSeconds) to "آخر إضافة",
                counters.stations.toString() to "محطة راديو",
                counters.version.ifBlank { "—" } to "نسخة التطبيق",
            )
            cards.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = EdSpace.screenX, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { (value, label) ->
                        StatCard(value, label, Modifier.weight(1f))
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            // ── المظهر ──────────────────────────────────────
            Spacer(Modifier.height(EdSpace.section))
            EdRule()
            EdCaps(
                "المظهر",
                Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 15.dp, bottom = 10.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = EdSpace.screenX),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ThemeOption("تلقائي", Lucide.Sparkles, themeMode == ThemeMode.SYSTEM, Modifier.weight(1f)) {
                    onThemeMode(ThemeMode.SYSTEM)
                }
                ThemeOption("نهاري", Lucide.Sun, themeMode == ThemeMode.LIGHT, Modifier.weight(1f)) {
                    onThemeMode(ThemeMode.LIGHT)
                }
                ThemeOption("ليلي", Lucide.Moon, themeMode == ThemeMode.DARK, Modifier.weight(1f)) {
                    onThemeMode(ThemeMode.DARK)
                }
            }

            // ── الصوت ───────────────────────────────────────
            Spacer(Modifier.height(EdSpace.section))
            EdRule()
            EdCaps(
                "الصوت",
                Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 15.dp, bottom = 8.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EdSpace.screenX, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("معادل صوتي وتقوية الباس", style = EdType.title, color = ed.ink)
                    Text(
                        "بيغيّر صوت السماعة والهيدفون",
                        style = EdType.meta,
                        color = ed.inkDim,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
                Switch(
                    checked = audioFxOn,
                    onCheckedChange = { audioFxOn = it; AudioFx.setEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ed.blueOn,
                        checkedTrackColor = ed.blue,
                        uncheckedThumbColor = ed.inkDim,
                        uncheckedTrackColor = ed.ruleStrong,
                    ),
                )
            }
            if (audioFxOn) {
                Text(
                    "قوة الباس",
                    style = EdType.caps,
                    color = ed.inkFaint,
                    modifier = Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 6.dp),
                )
                Slider(
                    value = bassLevel.toFloat(),
                    onValueChange = { bassLevel = it.toInt(); AudioFx.setBass(bassLevel) },
                    valueRange = 0f..1000f,
                    colors = SliderDefaults.colors(
                        thumbColor = ed.blue,
                        activeTrackColor = ed.blue,
                        inactiveTrackColor = ed.ruleStrong,
                    ),
                    modifier = Modifier.padding(horizontal = EdSpace.screenX),
                )
            }

            // ── المكتبة ─────────────────────────────────────
            Spacer(Modifier.height(EdSpace.section))
            EdRule()
            EdCaps(
                "المكتبة",
                Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 15.dp, bottom = 2.dp),
            )
            SettingsRow(
                icon = Lucide.Sparkles,
                title = "ضبط المكتبة",
                subtitle = "الأغاني اللي الفنان أو الألبوم فيها ناقص",
                onClick = onOpenMetadataFix,
            )
            SettingsRow(
                icon = Lucide.TrendingUp,
                title = "إحصائياتي",
                subtitle = "أكتر أغاني وفنانين سمعتهم",
                onClick = onOpenStats,
            )

            Spacer(Modifier.height(EdSpace.section))
            EdRule()
            Text(
                text = "أسمعني — كل الأغاني من تليفونك، مفيش تحميل من أي مصدر غير مرخّص.",
                style = EdType.meta,
                color = ed.inkFaint,
                modifier = Modifier.padding(
                    start = EdSpace.screenX,
                    end = EdSpace.screenX,
                    top = 14.dp,
                    bottom = 172.dp,
                ),
            )
        }
    }
}

/** كارت عدّاد: رقم كبير وفوقه/تحته وصف صغير. */
@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    val ed = LocalEd.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, ed.ruleStrong, RoundedCornerShape(18.dp))
            .background(ed.pill)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Text(
            text = value,
            style = EdType.h2,
            color = ed.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = EdType.caps,
            color = ed.inkFaint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    val ed = LocalEd.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = EdSpace.screenX, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EdIcon(icon, title, tint = ed.copperInk, size = 19.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = EdType.title, color = ed.ink)
            Text(subtitle, style = EdType.meta, color = ed.inkDim, modifier = Modifier.padding(top = 2.dp))
        }
        EdIcon(EdIcons.Arrow, "افتح", tint = ed.inkFaint, size = 16.dp)
    }
    EdRule()
}

@Composable
private fun ThemeOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val ed = LocalEd.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) ed.blue else ed.pill)
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EdIcon(
            icon,
            label,
            tint = if (selected) ed.blueOn else ed.inkDim,
            size = 21.dp,
        )
        Spacer(Modifier.height(7.dp))
        Text(
            label,
            style = EdType.meta,
            color = if (selected) ed.blueOn else ed.inkDim,
        )
    }
}

private fun durationLabel(ms: Long): String {
    if (ms <= 0L) return "—"
    val totalMinutes = ms / 60_000L
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 -> "$hours س $minutes د"
        else -> "$minutes د"
    }
}

private fun sizeLabel(bytes: Long): String = when {
    bytes <= 0L -> "—"
    bytes >= 1_000_000_000L -> String.format(Locale.US, "%.1f جيجا", bytes / 1_000_000_000.0)
    else -> "${bytes / 1_000_000L} ميجا"
}

private fun dateLabel(epochSeconds: Long): String {
    if (epochSeconds <= 0L) return "—"
    val fmt = SimpleDateFormat("d MMM yyyy", Locale("ar"))
    return fmt.format(Date(epochSeconds * 1000L))
}
