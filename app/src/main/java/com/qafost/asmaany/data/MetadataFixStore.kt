package com.qafost.asmaany.data

import android.content.Context
import org.json.JSONObject

/**
 * تصحيحات المستخدم للأغاني اللي ميتاداتاها ناقصة أو غلط.
 * بنخزّنها على الجهاز وبنطبّقها وقت قراءة المكتبة، فمش بنلمس ملفات الأغاني نفسها.
 */
class MetadataFixStore(context: Context) {

    private val prefs = context.getSharedPreferences("asmaany_fixes", Context.MODE_PRIVATE)

    data class Fix(val title: String, val artist: String, val album: String)

    fun all(): Map<Long, Fix> {
        val raw = prefs.getString(KEY, null) ?: return emptyMap()
        return try {
            val json = JSONObject(raw)
            json.keys().asSequence().associate { key ->
                val item = json.getJSONObject(key)
                key.toLong() to Fix(
                    title = item.optString("title"),
                    artist = item.optString("artist"),
                    album = item.optString("album"),
                )
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun put(songId: Long, fix: Fix) {
        val current = all().toMutableMap()
        current[songId] = fix
        save(current)
    }

    fun remove(songId: Long) {
        val current = all().toMutableMap()
        current.remove(songId)
        save(current)
    }

    private fun save(map: Map<Long, Fix>) {
        val json = JSONObject()
        map.forEach { (id, fix) ->
            json.put(
                id.toString(),
                JSONObject()
                    .put("title", fix.title)
                    .put("artist", fix.artist)
                    .put("album", fix.album),
            )
        }
        prefs.edit().putString(KEY, json.toString()).apply()
    }

    private companion object {
        const val KEY = "fixes_v1"
    }
}

/** بيقترح عنوان وفنان من اسم الملف: «الفنان - العنوان» أو «العنوان». */
fun suggestFromFileName(fileName: String): Pair<String, String> {
    val base = fileName.substringBeforeLast('.').replace('_', ' ').trim()
    val cleaned = base.replace(Regex("^\\d{1,3}\\s*[-.)]?\\s*"), "").trim()
    val parts = cleaned.split(" - ", " – ", "-")
    return if (parts.size >= 2) {
        parts[0].trim() to parts.drop(1).joinToString(" - ").trim()
    } else {
        "" to cleaned
    }
}
