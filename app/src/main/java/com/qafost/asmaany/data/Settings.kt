package com.qafost.asmaany.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** ألوان الأكسنت المتاحة في الإعدادات. */
enum class AccentChoice(val label: String, val color: Long) {
    BLUE("أزرق", 0xFF2F6BFF),
    VIOLET("بنفسجي", 0xFF7C5CFF),
    GREEN("أخضر", 0xFF12A150),
    AMBER("عسلي", 0xFFD99A00),
}

/** كل إعدادات التطبيق اللي بتتغيّر من صفحة الإعدادات. */
data class SettingsState(
    val accent: AccentChoice = AccentChoice.BLUE,
    val fontScale: Float = 1f,
    val resumeLastSong: Boolean = true,
    val shuffleByDefault: Boolean = false,
    val repeatAllByDefault: Boolean = false,
    val pauseOnUnplug: Boolean = true,
    val hideShortSongs: Boolean = true,
    val ignoreSystemTones: Boolean = true,
)

/**
 * مخزن الإعدادات: بيتقرا مرة عند فتح التطبيق، وكل تغيير بيتحفظ في
 * SharedPreferences فورًا فبيفضل بعد ما يقفل التطبيق.
 */
object SettingsStore {

    private const val PREFS = "asmaany_settings"

    private var prefs: SharedPreferences? = null

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    /** بيتنادى مرة واحدة من الـ Application. */
    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        _state.value = SettingsState(
            accent = runCatching {
                AccentChoice.valueOf(p.getString(KEY_ACCENT, AccentChoice.BLUE.name).orEmpty())
            }.getOrDefault(AccentChoice.BLUE),
            fontScale = p.getFloat(KEY_FONT_SCALE, 1f),
            resumeLastSong = p.getBoolean(KEY_RESUME_LAST, true),
            shuffleByDefault = p.getBoolean(KEY_SHUFFLE, false),
            repeatAllByDefault = p.getBoolean(KEY_REPEAT_ALL, false),
            pauseOnUnplug = p.getBoolean(KEY_PAUSE_UNPLUG, true),
            hideShortSongs = p.getBoolean(KEY_HIDE_SHORT, true),
            ignoreSystemTones = p.getBoolean(KEY_IGNORE_TONES, true),
        )
    }

    fun current(): SettingsState = _state.value

    fun update(transform: (SettingsState) -> SettingsState) {
        val next = transform(_state.value)
        _state.value = next
        prefs?.edit()
            ?.putString(KEY_ACCENT, next.accent.name)
            ?.putFloat(KEY_FONT_SCALE, next.fontScale)
            ?.putBoolean(KEY_RESUME_LAST, next.resumeLastSong)
            ?.putBoolean(KEY_SHUFFLE, next.shuffleByDefault)
            ?.putBoolean(KEY_REPEAT_ALL, next.repeatAllByDefault)
            ?.putBoolean(KEY_PAUSE_UNPLUG, next.pauseOnUnplug)
            ?.putBoolean(KEY_HIDE_SHORT, next.hideShortSongs)
            ?.putBoolean(KEY_IGNORE_TONES, next.ignoreSystemTones)
            ?.apply()
    }

    /** آخر أغنية اشتغلت — عشان خيار «استئناف آخر أغنية». */
    fun lastSongId(): Long = prefs?.getLong(KEY_LAST_SONG, -1L) ?: -1L

    fun setLastSongId(songId: Long) {
        prefs?.edit()?.putLong(KEY_LAST_SONG, songId)?.apply()
    }

    private const val KEY_ACCENT = "accent"
    private const val KEY_FONT_SCALE = "font_scale"
    private const val KEY_RESUME_LAST = "resume_last"
    private const val KEY_SHUFFLE = "shuffle_default"
    private const val KEY_REPEAT_ALL = "repeat_all"
    private const val KEY_PAUSE_UNPLUG = "pause_unplug"
    private const val KEY_HIDE_SHORT = "hide_short"
    private const val KEY_IGNORE_TONES = "ignore_tones"
    private const val KEY_LAST_SONG = "last_song_id"
}
