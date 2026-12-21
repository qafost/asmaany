package com.qafost.asmaany.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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

/** صفحة الإعدادات: مظهر، صوت، وأدوات المكتبة — كلها بنفس هيكل الصفحات. */
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
    onOpenMetadataFix: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenDuplicates: () -> Unit,
    onOpenDrive: () -> Unit,
    onBack: () -> Unit,
) {
    val ed = LocalEd.current
    val context = LocalContext.current
    var audioFxOn by remember { mutableStateOf(AudioFx.enabled.value) }
    var bassLevel by remember { mutableStateOf(AudioFx.bassStrength.value) }
    val version = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }

    EdPage(title = "الإعدادات", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            EdCaps(
                "المظهر",
                Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 16.dp, bottom = 10.dp),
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
                text = "أسمعني $version — كل الأغاني من تليفونك، مفيش تحميل من أي مصدر غير مرخّص.",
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
