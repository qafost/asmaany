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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qafost.asmaany.data.Song
import com.qafost.asmaany.ui.design.EdCaps
import com.qafost.asmaany.ui.design.EdCover
import com.qafost.asmaany.ui.design.EdPage
import com.qafost.asmaany.ui.design.EdRule
import com.qafost.asmaany.ui.design.EdSpace
import com.qafost.asmaany.ui.design.EdType
import com.qafost.asmaany.ui.design.LocalEd

/**
 * خيارات الأغنية: صورة الغلاف، الإخفاء، والحذف.
 * الإخفاء هو الافتراضي — ملف الأغنية بيفضل على التليفون زي ما هو.
 */
@Composable
fun SongOptionsPage(
    song: Song,
    hasCustomCover: Boolean,
    busy: Boolean,
    message: String?,
    onBack: () -> Unit,
    onPickFromDevice: () -> Unit,
    onFetchFromUrl: (String) -> Unit,
    onRemoveCover: () -> Unit,
    onHide: () -> Unit,
    onDeleteFile: () -> Unit,
) {
    val ed = LocalEd.current
    var url by remember(song.id) { mutableStateOf("") }

    EdPage(title = "خيارات الأغنية", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = EdSpace.screenX, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EdCover(
                    songId = song.id,
                    seed = song.displayTitle,
                    modifier = Modifier.size(84.dp),
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        song.displayTitle,
                        style = EdType.h3,
                        color = ed.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        song.displayArtist.ifBlank { "فنان غير معروف" },
                        style = EdType.meta,
                        color = ed.inkDim,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            EdRule()

            EdCaps("صورة الغلاف", Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 15.dp, bottom = 8.dp))
            Action("اختار صورة من الجهاز", "هتتخزن جوه التطبيق وملف الأغنية مش بيتلمس", onPickFromDevice)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = EdSpace.screenX, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextField(
                    value = url,
                    onValueChange = { url = it },
                    singleLine = true,
                    placeholder = { Text("أو حط رابط صورة من النت", style = EdType.meta, color = ed.inkFaint) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    shape = RoundedCornerShape(14.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = ed.pill,
                        unfocusedContainerColor = ed.pill,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = ed.ink,
                        unfocusedTextColor = ed.ink,
                        cursorColor = ed.blue,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (busy) "…" else "نزّل",
                    style = EdType.title,
                    color = ed.blueOn,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (url.isBlank() || busy) ed.ruleStrong else ed.blue)
                        .clickable(enabled = url.isNotBlank() && !busy) { onFetchFromUrl(url.trim()) }
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                )
            }
            if (hasCustomCover) {
                Action("شيل الصورة المخصّصة", "ترجع لأيقونة التطبيق أو الغلاف المدمج", onRemoveCover)
            }
            if (message != null) {
                Text(
                    message,
                    style = EdType.meta,
                    color = ed.copperInk,
                    modifier = Modifier.padding(horizontal = EdSpace.screenX, vertical = 8.dp),
                )
            }

            Spacer(Modifier.height(EdSpace.section))
            EdRule()
            EdCaps("المكتبة", Modifier.padding(start = EdSpace.screenX, end = EdSpace.screenX, top = 15.dp, bottom = 8.dp))
            Action(
                title = "إخفاء من التطبيق",
                subtitle = "الأغنية تختفي من المكتبة وملفها يفضل على التليفون",
                onClick = onHide,
            )
            Action(
                title = "حذف الملف نهائيًا",
                subtitle = "هيطلب تأكيد من أندرويد، وبعدها الملف بيتشال من التليفون",
                onClick = onDeleteFile,
                danger = true,
            )
            Spacer(Modifier.height(172.dp))
        }
    }
}

@Composable
private fun Action(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    danger: Boolean = false,
) {
    val ed = LocalEd.current
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = EdSpace.screenX, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(title, style = EdType.title, color = if (danger) ed.copperInk else ed.ink)
        Text(subtitle, style = EdType.meta, color = ed.inkDim)
    }
    EdRule()
}
