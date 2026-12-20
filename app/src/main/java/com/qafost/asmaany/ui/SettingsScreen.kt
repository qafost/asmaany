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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import com.qafost.asmaany.player.AudioFx
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Car
import com.composables.icons.lucide.Copy
import com.composables.icons.lucide.Moon
import com.composables.icons.lucide.Sparkles
import com.composables.icons.lucide.Sun
import com.composables.icons.lucide.TrendingUp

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
    var audioFxOn by remember { mutableStateOf(AudioFx.enabled.value) }
    var bassLevel by remember { mutableStateOf(AudioFx.bassStrength.value) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(
                icon = Lucide.ArrowLeft,
                contentDescription = "رجوع",
                onClick = onBack,
                size = 40.dp,
                background = SoftButton,
            )
            Spacer(Modifier.width(12.dp))
            Text("الإعدادات", style = MaterialTheme.typography.headlineMedium)
        }

        Text(
            "المظهر",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp),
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

        Spacer(Modifier.height(26.dp))
        Text(
            "الصوت",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Card)
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("معادل صوتي وتقوية الباس", style = MaterialTheme.typography.titleMedium)
                    Text("بيغيّر صوت السماعة والهيدفون", style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = audioFxOn,
                    onCheckedChange = { audioFxOn = it; AudioFx.setEnabled(it) },
                )
            }
            if (audioFxOn) {
                Spacer(Modifier.height(10.dp))
                Text("قوة الباس", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = bassLevel.toFloat(),
                    onValueChange = { bassLevel = it.toInt(); AudioFx.setBass(bassLevel) },
                    valueRange = 0f..1000f,
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        Text(
            "المكتبة",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .clip(CircleShape)
                .background(Card)
                .clickable(onClick = onOpenMetadataFix)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Lucide.Sparkles, contentDescription = null, tint = Accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("ضبط المكتبة", style = MaterialTheme.typography.titleMedium)
                Text(
                    "الأغاني اللي الفنان أو الألبوم فيها ناقص",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .clip(CircleShape)
                .background(Card)
                .clickable(onClick = onOpenStats)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Lucide.TrendingUp, contentDescription = null, tint = Accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("إحصائياتي", style = MaterialTheme.typography.titleMedium)
                Text("أكتر أغاني وفنانين سمعتهم", style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "أسمعني 1.1.5 — كل الأغاني من تليفونك، مفيش تحميل من أي مصدر غير مرخّص.",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 22.dp),
        )
    }
}

@Composable
private fun ThemeOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) AccentSoft else Card)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) AccentText else TextSecondary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) AccentText else TextSecondary,
        )
    }
}
