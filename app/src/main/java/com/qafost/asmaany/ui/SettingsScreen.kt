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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Moon
import com.composables.icons.lucide.Sparkles
import com.composables.icons.lucide.Sun
import com.composables.icons.lucide.TrendingUp
import com.qafost.asmaany.data.AccentChoice
import com.qafost.asmaany.data.SettingsStore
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

/** أرقام سريعة فوق صفحة الإعدادات — مش عدادات كتير، مجرد ملخص. */
data class LibraryCounters(
    val songs: Int = 0,
    val albums: Int = 0,
    val totalDurationMs: Long = 0L,
    val version: String = "",
)

/**
 * صفحة الإعدادات: كل سويتش هنا بيغيّر حاجة بجد وبيفضل محفوظ
 * بعد ما التطبيق يقفل — مفيش سويتش للديكور.
 */
@Composable
fun SettingsScreen(
    counters: LibraryCounters,
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
    onOpenMetadataFix: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenDuplicates: () -> Unit,
    onOpenDrive: () -> Unit,
    onOpenHiddenSongs: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onRescanLibrary: () -> Unit,
    onBack: () -> Unit,
) {
    val ed = LocalEd.current
    val settings by SettingsStore.state.collectAsState()

    EdPage(title = "الإعدادات", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // ── ملخص سريع ───────────────────────────────────
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EdSpace.screenX, vertical = 16.dp),
            ) {
                Summary(counters.songs.toString(), "أغنية", Modifier.weight(1f))
                Summary(counters.albums.toString(), "ألبوم", Modifier.weight(1f))
                Summary(durationLabel(counters.totalDurationMs), "مدة المكتبة", Modifier.weight(1f))
            }

            // ── المظهر ──────────────────────────────────────
            EdRule()
            EdCaps("المظهر", SectionPad())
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

            Spacer(Modifier.height(18.dp))
            EdCaps("لون الأكسنت", SectionPad(bottom = 10))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = EdSpace.screenX),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AccentChoice.values().forEach { choice ->
                    val selected = settings.accent == choice
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(choice.color))
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = if (selected) ed.ink else Color.Transparent,
                                shape = CircleShape,
                            )
                            .clickable { SettingsStore.update { it.copy(accent = choice) } },
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            EdCaps("حجم الخط", SectionPad(bottom = 10))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = EdSpace.screenX),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf(0.92f to "صغير", 1f to "عادي", 1.12f to "كبير").forEach { (scale, label) ->
                    val selected = kotlin.math.abs(settings.fontScale - scale) < 0.01f
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) ed.blue else ed.pill)
                            .clickable { SettingsStore.update { it.copy(fontScale = scale) } }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            style = EdType.meta,
                            color = if (selected) ed.blueOn else ed.inkDim,
                        )
                    }
                }
            }

            // ── التشغيل ─────────────────────────────────────
            Spacer(Modifier.height(EdSpace.section))
            EdRule()
            EdCaps("التشغيل", SectionPad())
            SettingSwitch(
                title = "استئناف آخر أغنية",
                subtitle = "أول ما تفتح التطبيق تبقى جاهزة في المشغّل",
                checked = settings.resumeLastSong,
            ) { on -> SettingsStore.update { it.copy(resumeLastSong = on) } }
            SettingSwitch(
                title = "العشوائي افتراضيًا",
                subtitle = "أي قايمة تشغّلها تبدأ عشوائي",
                checked = settings.shuffleByDefault,
            ) { on -> SettingsStore.update { it.copy(shuffleByDefault = on) } }
            SettingSwitch(
                title = "تكرار القايمة",
                subtitle = "لما القايمة تخلص ترجع تبدأ من أولها",
                checked = settings.repeatAllByDefault,
            ) { on -> SettingsStore.update { it.copy(repeatAllByDefault = on) } }
            SettingSwitch(
                title = "الوقوف عند فصل السماعة",
                subtitle = "لو شلت الهيدفون الصوت بيقف لوحده",
                checked = settings.pauseOnUnplug,
            ) { on -> SettingsStore.update { it.copy(pauseOnUnplug = on) } }
            ActionRow(
                icon = EdIcons.Clock,
                title = "مؤقت النوم",
                subtitle = "يقفل الصوت بعد مدة تختارها",
                onClick = onOpenSleepTimer,
            )

            // ── المكتبة ─────────────────────────────────────
            Spacer(Modifier.height(EdSpace.section))
            EdRule()
            EdCaps("المكتبة", SectionPad())
            SettingSwitch(
                title = "إخفاء الأغاني القصيرة",
                subtitle = "أي حاجة أقل من ٣٠ ثانية مش هتظهر في المكتبة",
                checked = settings.hideShortSongs,
            ) { on -> SettingsStore.update { it.copy(hideShortSongs = on) } }
            SettingSwitch(
                title = "تجاهل نغمات النظام",
                subtitle = "نغمات التنبيه والمنبه ومجلد ui",
                checked = settings.ignoreSystemTones,
            ) { on -> SettingsStore.update { it.copy(ignoreSystemTones = on) } }
            ActionRow(
                icon = EdIcons.Download,
                title = "إعادة فحص المكتبة",
                subtitle = "بيدوّر على الملفات الجديدة تاني",
                onClick = onRescanLibrary,
            )
            ActionRow(
                icon = EdIcons.Close,
                title = "الأغاني المخفية",
                subtitle = "أي أغنية خبّيتها ترجّعها من هنا",
                onClick = onOpenHiddenSongs,
            )
            ActionRow(
                icon = EdIcons.Vinyl,
                title = "الأغاني المكررة",
                subtitle = "نفس الأغنية بأكتر من ملف",
                onClick = onOpenDuplicates,
            )
            ActionRow(
                icon = EdIcons.Broadcast,
                title = "وضع السواقة",
                subtitle = "أزرار كبيرة تتنقر من غير ما تبص",
                onClick = onOpenDrive,
            )
            ActionRow(
                icon = Lucide.Sparkles,
                title = "ضبط المكتبة",
                subtitle = "الأغاني اللي الفنان أو الألبوم فيها ناقص",
                onClick = onOpenMetadataFix,
            )
            ActionRow(
                icon = Lucide.TrendingUp,
                title = "إحصائياتي",
                subtitle = "أكتر أغاني وفنانين سمعتهم",
                onClick = onOpenStats,
            )

            Spacer(Modifier.height(EdSpace.section))
            EdRule()
            Text(
                text = "أسمعني ${counters.version.ifBlank { "—" }} — كل الأغاني من تليفونك، مفيش تحميل من أي مصدر غير مرخّص.",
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

private fun SectionPad(top: Int = 15, bottom: Int = 10): Modifier = Modifier.padding(
    start = EdSpace.screenX,
    end = EdSpace.screenX,
    top = top.dp,
    bottom = bottom.dp,
)

@Composable
private fun Summary(value: String, label: String, modifier: Modifier = Modifier) {
    val ed = LocalEd.current
    Column(modifier) {
        Text(value, style = EdType.h2, color = ed.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(label, style = EdType.caps, color = ed.inkFaint, modifier = Modifier.padding(top = 3.dp))
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val ed = LocalEd.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = EdSpace.screenX, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = EdType.title, color = ed.ink)
            Text(
                subtitle,
                style = EdType.meta,
                color = ed.inkDim,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ed.blueOn,
                checkedTrackColor = ed.blue,
                uncheckedThumbColor = ed.inkDim,
                uncheckedTrackColor = ed.ruleStrong,
            ),
        )
    }
    EdRule()
}

@Composable
private fun ActionRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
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
        EdIcon(icon, label, tint = if (selected) ed.blueOn else ed.inkDim, size = 21.dp)
        Spacer(Modifier.height(7.dp))
        Text(label, style = EdType.meta, color = if (selected) ed.blueOn else ed.inkDim)
    }
}

private fun durationLabel(ms: Long): String {
    if (ms <= 0L) return "—"
    val totalMinutes = ms / 60_000L
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "$hours س $minutes د" else "$minutes د"
}
