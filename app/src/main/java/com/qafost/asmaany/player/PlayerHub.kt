package com.qafost.asmaany.player

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.qafost.asmaany.data.ArtworkProvider
import com.qafost.asmaany.data.RadioStation
import com.qafost.asmaany.data.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** حالة اللي بيتشغّل دلوقتي، اللي الشاشات بتقرا منها. */
data class NowPlayingState(
    val connected: Boolean = false,
    val hasItem: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val artworkSongId: Long? = null,
    val songId: Long? = null,
    val isRadio: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    /** لو مؤقت النوم شغال: الوقت اللي هيقف عنده بالمللي ثانية، وإلا صفر. */
    val sleepTimerEndsAt: Long = 0L,
    /** اسم الأغنية الجاية في القايمة، فاضي لو مفيش. */
    val nextTitle: String = "",
    val nextSubtitle: String = "",
)

/** عنصر في قائمة الانتظار الحالية. */
data class QueueEntry(
    val index: Int,
    val title: String,
    val subtitle: String,
    val songId: Long?,
    val isCurrent: Boolean,
)

/**
 * حلقة الوصل بين الواجهة وخدمة التشغيل.
 * الواجهة بتنادي هنا، والخدمة هي اللي بتشغّل الصوت.
 */
object PlayerHub {

    private var controller: MediaController? = null
    private var appContext: Context? = null
    private var scope: CoroutineScope? = null
    private var ticker: Job? = null
    private var sleepJob: Job? = null

    private val _state = MutableStateFlow(NowPlayingState())
    val state: StateFlow<NowPlayingState> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            refresh()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            // بنسجّل الاستماع أول ما الأغنية تبدأ
            val id = mediaItem?.mediaId?.removePrefix("song:")?.toLongOrNull() ?: return
            val stats = appContext?.let { com.qafost.asmaany.data.ListenStats(it) } ?: return
            stats.record(
                songId = id,
                title = mediaItem.mediaMetadata.title?.toString().orEmpty(),
                artist = mediaItem.mediaMetadata.artist?.toString().orEmpty(),
                listenedMs = mediaItem.mediaMetadata.extras?.getLong("durationMs", 0L) ?: 0L,
            )
            refresh()
        }
    }

    fun start(context: Context, coroutineScope: CoroutineScope) {
        if (controller != null) return
        appContext = context.applicationContext
        scope = coroutineScope

        val token = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java),
        )
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                controller = try {
                    future.get()
                } catch (_: Exception) {
                    null
                }
                controller?.addListener(listener)
                refresh()
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    fun playSongs(songs: List<Song>, startIndex: Int) {
        val current = controller ?: return
        if (songs.isEmpty()) return
        val items = songs.map { songItem(it) }
        val index = startIndex.coerceIn(0, items.lastIndex)
        current.setMediaItems(items, index, 0L)
        val settings = com.qafost.asmaany.data.SettingsStore.current()
        current.shuffleModeEnabled = settings.shuffleByDefault
        current.repeatMode = if (settings.repeatAllByDefault) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
        current.prepare()
        current.play()
        songs.getOrNull(index)?.let { com.qafost.asmaany.data.SettingsStore.setLastSongId(it.id) }
        refresh()
    }

    /**
     * يحضّر قايمة الأغاني على أغنية معيّنة من غير ما يشغّل —
     * بيستخدمها خيار «استئناف آخر أغنية» عند فتح التطبيق.
     */
    fun prepareSongs(songs: List<Song>, startIndex: Int) {
        val current = controller ?: return
        if (songs.isEmpty()) return
        val items = songs.map { songItem(it) }
        val index = startIndex.coerceIn(0, items.lastIndex)
        current.setMediaItems(items, index, 0L)
        current.prepare()
        current.pause()
        refresh()
    }

    /** تشغيل ملف جاي من برّه التطبيق (مثلاً مشاركة من واتساب) من غير ما يتخزن في المكتبة. */
    fun playUri(uri: String, title: String, artist: String) {
        val current = controller ?: return
        val item = MediaItem.Builder()
            .setMediaId("shared")
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title.ifBlank { "ملف مشترك" })
                    .setArtist(artist.ifBlank { "من برّه التطبيق" })
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .build(),
            )
            .build()
        current.setMediaItem(item)
        current.prepare()
        current.play()
        refresh()
    }

    fun playRadio(station: RadioStation) {
        val current = controller ?: return
        val item = MediaItem.Builder()
            .setMediaId("radio:${station.id}")
            .setUri(station.streamUrl)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(station.name)
                    .setArtist("بث مباشر · ${station.tagline}")
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .build(),
            )
            .build()
        current.setMediaItem(item)
        current.prepare()
        current.play()
        refresh()
    }

    /** مؤقت النوم: بيوقف التشغيل بعد عدد الدقايق، أو بيلغيه لو minutes = null. */
    fun setSleepTimer(minutes: Int?) {
        sleepJob?.cancel()
        sleepJob = null
        if (minutes == null) {
            _state.value = _state.value.copy(sleepTimerEndsAt = 0L)
            return
        }
        val deadline = System.currentTimeMillis() + minutes * 60_000L
        _state.value = _state.value.copy(sleepTimerEndsAt = deadline)
        sleepJob = scope?.launch {
            while (isActive && System.currentTimeMillis() < deadline) {
                delay(1_000L)
                _state.value = _state.value.copy(sleepTimerEndsAt = deadline)
            }
            if (isActive) {
                controller?.pause()
                _state.value = _state.value.copy(sleepTimerEndsAt = 0L)
                refresh()
            }
        }
    }

    fun togglePlayPause() {
        val current = controller ?: return
        if (current.isPlaying) current.pause() else current.play()
        refresh()
    }

    fun next() {
        controller?.seekToNextMediaItem()
        refresh()
    }

    fun previous() {
        val current = controller ?: return
        if (current.currentPosition > 4000L) current.seekTo(0L) else current.seekToPreviousMediaItem()
        refresh()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
        refresh()
    }

    /** قائمة الانتظار اللي في المشغّل دلوقتي، بالترتيب. */
    fun queue(): List<QueueEntry> {
        val current = controller ?: return emptyList()
        val now = current.currentMediaItemIndex
        return (0 until current.mediaItemCount).map { i ->
            val item = current.getMediaItemAt(i)
            val meta = item.mediaMetadata
            QueueEntry(
                index = i,
                title = meta.title?.toString().orEmpty(),
                subtitle = meta.artist?.toString().orEmpty(),
                songId = item.mediaId.toLongOrNull(),
                isCurrent = i == now,
            )
        }
    }

    /** ينطّ على عنصر من القايمة ويشغّله. */
    fun playQueueIndex(index: Int) {
        val current = controller ?: return
        if (index in 0 until current.mediaItemCount) {
            current.seekTo(index, 0L)
            current.play()
            refresh()
        }
    }

    fun toggleShuffle() {
        val current = controller ?: return
        current.shuffleModeEnabled = !current.shuffleModeEnabled
        refresh()
    }

    fun cycleRepeat() {
        val current = controller ?: return
        current.repeatMode = when (current.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        refresh()
    }

    private fun songItem(song: Song): MediaItem =
        MediaItem.Builder()
            .setMediaId(song.id.toString())
            .setUri(song.uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(song.displayTitle)
                    .setArtist(song.displayArtist)
                    .setAlbumTitle(song.displayAlbum)
                    .setArtworkUri(ArtworkProvider.uriFor(song.id))
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .build(),
            )
            .build()

    private fun refresh() {
        val current = controller
        if (current == null) {
            _state.value = NowPlayingState(connected = false)
            return
        }

        val metadata = current.currentMediaItem?.mediaMetadata
        val mediaId = current.currentMediaItem?.mediaId.orEmpty()
        val isRadio = mediaId.startsWith("radio:")
        val songId = if (!isRadio && mediaId.isNotBlank()) mediaId.toLongOrNull() else null
        val duration = current.duration.takeIf { it > 0L } ?: 0L
        val nextMeta = runCatching {
            val next = current.currentMediaItemIndex + 1
            if (next < current.mediaItemCount) current.getMediaItemAt(next).mediaMetadata else null
        }.getOrNull()

        _state.value = NowPlayingState(
            connected = true,
            hasItem = current.currentMediaItem != null,
            isPlaying = current.isPlaying,
            isBuffering = current.playbackState == Player.STATE_BUFFERING,
            title = metadata?.title?.toString().orEmpty(),
            subtitle = metadata?.artist?.toString().orEmpty(),
            artworkSongId = songId,
            songId = songId,
            isRadio = isRadio,
            positionMs = current.currentPosition.coerceAtLeast(0L),
            durationMs = duration,
            shuffle = current.shuffleModeEnabled,
            repeatMode = current.repeatMode,
            sleepTimerEndsAt = _state.value.sleepTimerEndsAt,
            nextTitle = nextMeta?.title?.toString().orEmpty(),
            nextSubtitle = nextMeta?.artist?.toString().orEmpty(),
        )
        updateTicker()
        appContext?.let { context ->
            com.qafost.asmaany.widget.AsmaanyWidgetProvider.refresh(
                context,
                _state.value.title,
                _state.value.subtitle,
                _state.value.isPlaying,
            )
        }
    }

    private fun updateTicker() {
        val playing = _state.value.isPlaying && !_state.value.isRadio
        if (playing && ticker == null) {
            ticker = scope?.launch {
                while (isActive) {
                    val current = controller
                    if (current == null || !current.isPlaying) break
                    _state.value = _state.value.copy(
                        positionMs = current.currentPosition.coerceAtLeast(0L),
                        durationMs = current.duration.takeIf { it > 0L } ?: _state.value.durationMs,
                    )
                    delay(500L)
                }
                ticker = null
            }
        } else if (!playing) {
            ticker?.cancel()
            ticker = null
        }
    }
}
