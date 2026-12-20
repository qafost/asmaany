package com.qafost.asmaany.data

import android.content.Context
import org.json.JSONObject

/** أغنية اتسمعت كام مرة. */
data class SongPlay(val songId: Long, val title: String, val artist: String, val plays: Int)

/**
 * إحصائيات الاستماع: بتتخزن محليًا على التليفون في SharedPreferences.
 * مفيش أي حاجة بتطلع برّه الجهاز.
 */
class ListenStats(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("asmaany_stats", Context.MODE_PRIVATE)

    fun record(songId: Long, title: String, artist: String, listenedMs: Long) {
        val all = read()
        val key = songId.toString()
        val entry = all.optJSONObject(key) ?: JSONObject()
        entry.put("title", title)
        entry.put("artist", artist)
        entry.put("plays", entry.optInt("plays", 0) + 1)
        entry.put("ms", entry.optLong("ms", 0L) + listenedMs.coerceAtLeast(0L))
        all.put(key, entry)
        prefs.edit().putString(KEY, all.toString()).apply()
    }

    fun totalPlays(): Int = entries().sumOf { it.optInt("plays", 0) }

    fun totalMinutes(): Int = (entries().sumOf { it.optLong("ms", 0L) } / 60000L).toInt()

    fun topSongs(limit: Int = 20): List<SongPlay> = entries()
        .map {
            SongPlay(
                songId = it.optString("id").toLongOrNull() ?: 0L,
                title = it.optString("title"),
                artist = it.optString("artist"),
                plays = it.optInt("plays", 0),
            )
        }
        .sortedByDescending { it.plays }
        .take(limit)

    fun topArtists(limit: Int = 10): List<Pair<String, Int>> = entries()
        .groupBy { it.optString("artist").ifBlank { "فنان غير معروف" } }
        .map { (artist, rows) -> artist to rows.sumOf { it.optInt("plays", 0) } }
        .sortedByDescending { it.second }
        .take(limit)

    fun clear() = prefs.edit().remove(KEY).apply()

    private fun entries(): List<JSONObject> {
        val all = read()
        return all.keys().asSequence().mapNotNull { key ->
            all.optJSONObject(key)?.apply { put("id", key) }
        }.toList()
    }

    private fun read(): JSONObject = runCatching {
        JSONObject(prefs.getString(KEY, "{}") ?: "{}")
    }.getOrDefault(JSONObject())

    private companion object {
        const val KEY = "plays"
    }
}
