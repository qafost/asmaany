package com.qafost.asmaany.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * كل حاجة بتتقرأ من مكتبة التليفون: الأغاني، الألبومات، الفنانين، وصور الغلاف.
 * مفيش سيرفر ومفيش نت هنا خالص.
 */
class MusicLibrary(context: Context) {

    private val appContext = context.applicationContext
    private val artCache = LruCache<String, Bitmap>(16)
    private val playlistStore = PlaylistStore(appContext)
    private val fixStore = MetadataFixStore(appContext)

    suspend fun loadSongs(includeHidden: Boolean = false): List<Song> =
        withContext(Dispatchers.IO) { querySongs(includeHidden) }

    private fun querySongs(includeHidden: Boolean = false): List<Song> {
        val settings = SettingsStore.current()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.SIZE,
        )
        // متسامحين مع IS_MUSIC: بعض الملفات بيجيلها NULL من ماسح الميديا،
        // فبنقبل غير الصفر أو NULL، وبعدين بنفلتر المدة والمسار في الكود.
        // مفيش فلترة صارمة هنا: بعض الملفات بيجيلها IS_MUSIC أو DURATION = NULL
        // من ماسح الميديا. بنفلتر في الكود بعد ما نقرا كل صف.
        // بنقرا كل صفول الصوت وبعدين نفلتر في الكود — أضمن من أي شرط SQL
        // لأن بعض الأجهزة بترجع IS_MUSIC/DURATION = NULL.
        val selection: String? = null
        val songs = ArrayList<Song>(256)

        appContext.contentResolver.query(collection, projection, selection, null, null)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val trackCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
            val addedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)

            val pathCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
            while (cursor.moveToNext()) {
                val path = if (pathCol >= 0) cursor.getString(pathCol).orEmpty() else ""
                if (settings.ignoreSystemTones &&
                    (path.contains("/Ringtones/", true) ||
                        path.contains("/Notifications/", true) ||
                        path.contains("/Alarms/", true) ||
                        path.contains("/ui/", true))
                ) {
                    continue
                }
                val durationMs = if (cursor.isNull(durationCol)) 0L else cursor.getLong(durationCol)
                val minDurationMs = if (settings.hideShortSongs) 30_000L else 15_000L
                if (durationMs in 1 until minDurationMs) {
                    // مقاطع قصيرة جدًا غالبًا نغمات أو تنبيهات
                    continue
                }
                val id = cursor.getLong(idCol)
                songs += Song(
                    id = id,
                    uri = Uri.withAppendedPath(collection, id.toString()).toString(),
                    title = cursor.getString(titleCol).orEmpty(),
                    artist = cursor.getString(artistCol).orEmpty(),
                    album = cursor.getString(albumCol).orEmpty(),
                    albumId = cursor.getLong(albumIdCol),
                    durationMs = durationMs,
                    trackNumber = cursor.getInt(trackCol) % 1000,
                    year = cursor.getInt(yearCol),
                    dateAdded = cursor.getLong(addedCol),
                    sizeBytes = if (cursor.isNull(sizeCol)) 0L else cursor.getLong(sizeCol),
                    folder = folderName(path),
                )
            }
        }
        if (!includeHidden) {
            val hidden = HiddenSongs.ids(appContext)
            if (hidden.isNotEmpty()) {
                songs.removeAll { it.id in hidden }
            }
        }
        val fixes = fixStore.all()
        if (fixes.isNotEmpty()) {
            for (index in songs.indices) {
                val fix = fixes[songs[index].id] ?: continue
                val song = songs[index]
                songs[index] = song.copy(
                    title = fix.title.ifBlank { song.title },
                    artist = fix.artist.ifBlank { song.artist },
                    album = fix.album.ifBlank { song.album },
                )
            }
        }
        android.util.Log.d("Asmaany", "library: rows=${songs.size}")
        return songs.sortedWith(compareBy({ it.displayTitle }, { it.displayArtist }))
    }

    private fun folderName(path: String): String {
        if (path.isBlank()) return "ملفات تانية"
        val parts = path.split("/").filter { it.isNotBlank() }
        return when {
            parts.size >= 3 -> parts[parts.size - 2]
            parts.size == 2 -> parts[0]
            else -> "ملفات تانية"
        }
    }

    /** مجلدات المكتبة مع أغاني كل مجلد. */
    fun foldersOf(songs: List<Song>): List<Pair<String, List<Song>>> =
        songs.groupBy { it.folder.ifBlank { "ملفات تانية" } }
            .toList()
            .sortedBy { it.first }

    fun albumsOf(songs: List<Song>): List<Album> =
        songs.groupBy { if (it.albumId != 0L) it.albumId else -it.displayAlbum.hashCode().toLong() }
            .map { (albumId, albumSongs) ->
                Album(
                    id = albumId,
                    name = albumSongs.first().displayAlbum,
                    artist = albumSongs.first().displayArtist,
                    songs = albumSongs.sortedBy { it.trackNumber },
                )
            }
            .sortedBy { it.name }

    fun artistsOf(songs: List<Song>): List<Artist> =
        songs.groupBy { it.displayArtist }
            .map { (name, artistSongs) -> Artist(name = name, songs = artistSongs) }
            .sortedBy { it.name }

    suspend fun artwork(song: Song): Bitmap? = withContext(Dispatchers.IO) {
        artCache.get(song.uri)?.let { return@withContext it }
        // 1) الغلاف المدمج جوه الملف نفسه
        val bytes = embeddedPicture(song)
        var bitmap = bytes?.let { decodeSampled(it, 768) }
        // 2) لو مفيش، نجرب غلاف الألبوم من MediaStore (ماسح الميديا بيجمّعه لوحده)
        if (bitmap == null) bitmap = mediaStoreArtwork(song.uri)
        if (bitmap != null) artCache.put(song.uri, bitmap)
        bitmap
    }

    private fun mediaStoreArtwork(uri: String): Bitmap? = try {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            appContext.contentResolver.loadThumbnail(
                Uri.parse(uri),
                android.util.Size(768, 768),
                null,
            )
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }

    private fun embeddedPicture(song: Song): ByteArray? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(appContext, Uri.parse(song.uri))
            retriever.embeddedPicture
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun decodeSampled(bytes: ByteArray, targetPx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= targetPx) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }

    /** صورة الغلاف لأغنية بالـ id بتاعها (بتُستخدم في الواجهة وشاشة القفل). */
    suspend fun artworkById(songId: Long): Bitmap? = withContext(Dispatchers.IO) {
        // غلاف مخصّص من عند صاحب المكتبة بياخد الأولوية على المدمج في الملف.
        CoverStore.bitmap(appContext, songId)?.let { return@withContext it }
        val uri = android.content.ContentUris
            .withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, songId)
            .toString()
        artCache.get(uri)?.let { return@withContext it }
        artwork(Song(songId, uri, "", "", "", 0L, 0L, 0, 0, 0L))
    }

    fun metadataFixes(): Map<Long, MetadataFixStore.Fix> = fixStore.all()

    fun saveMetadataFix(songId: Long, title: String, artist: String, album: String) =
        fixStore.put(songId, MetadataFixStore.Fix(title, artist, album))

    /** يرجّع الاسم الأصلي اللي جاي من الملف. */
    fun clearMetadataFix(songId: Long) = fixStore.remove(songId)

    /** الأغاني اللي محتاجة ضبط: فنان أو ألبوم فاضي، أو العنوان مجرد اسم ملف. */
    fun songsNeedingFix(songs: List<Song>): List<Song> = songs.filter { song ->
        song.artist.isBlank() ||
            song.artist.equals("<unknown>", true) ||
            song.displayArtist == "فنان غير معروف" ||
            song.title.isBlank()
    }

    fun playlists(): List<Playlist> = playlistStore.load()

    fun savePlaylists(playlists: List<Playlist>) = playlistStore.save(playlists)
}
