package com.qafost.asmaany.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** تخزين قوايم التشغيل على الجهاز نفسه (SharedPreferences + JSON). */
class PlaylistStore(context: Context) {

    private val prefs = context.getSharedPreferences("asmaany_playlists", Context.MODE_PRIVATE)

    fun load(): List<Playlist> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val obj = array.getJSONObject(index)
                val ids = obj.optJSONArray("songIds") ?: JSONArray()
                Playlist(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    songIds = (0 until ids.length()).map { ids.getLong(it) },
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(playlists: List<Playlist>) {
        val array = JSONArray()
        playlists.forEach { playlist ->
            val obj = JSONObject()
            obj.put("id", playlist.id)
            obj.put("name", playlist.name)
            val ids = JSONArray()
            playlist.songIds.forEach { ids.put(it) }
            obj.put("songIds", ids)
            array.put(obj)
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private companion object {
        const val KEY = "playlists_v1"
    }
}
