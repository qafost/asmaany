package com.qafost.asmaany.data

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream

/** سطر كلمات، ولو الأغنية متزامنة بيبقى معاه وقته بالمللي ثانية. */
data class LyricLine(val timeMs: Long, val text: String)

/**
 * كلمات أغنية — كلها من جهاز صاحبه: تاج جوه الملف، أو ملف .lrc جنبه،
 * أو كلمات هو كتبها/لزقها بنفسه. مفيش أي خدمة أونلاين هنا.
 */
data class Lyrics(
    val lines: List<LyricLine>,
    val synced: Boolean,
    val source: Source,
) {
    enum class Source { NONE, TAG, SIDECAR, USER }

    val isEmpty: Boolean get() = lines.isEmpty()

    /** رقم السطر الشغال دلوقتي، أو -1 لو مش متزامنة. */
    fun activeIndex(positionMs: Long): Int {
        if (!synced) return -1
        var found = -1
        for (i in lines.indices) {
            if (lines[i].timeMs <= positionMs) found = i else break
        }
        return found
    }

    companion object {
        val Empty = Lyrics(emptyList(), false, Source.NONE)
    }
}

/**
 * تحميل الكلمات وحفظها.
 *
 * الترتيب: كلمات المستخدم المحفوظة، وبعدين تاج ID3 (USLT/SYLT)،
 * وبعدين ملف .lrc جنب الأغنية.
 */
object LyricsLoader {

    private const val PREFS = "asmaany_lyrics"

    suspend fun load(context: Context, song: Song): Lyrics = withContext(Dispatchers.IO) {
        saved(context, song.id)?.let { return@withContext parse(it, Lyrics.Source.USER) }
        fromTag(context, song)?.let { return@withContext it }
        fromSidecar(context, song)?.let { return@withContext it }
        Lyrics.Empty
    }

    fun saved(context: Context, songId: Long): String? =
        prefs(context).getString(songId.toString(), null)?.takeIf { it.isNotBlank() }

    fun save(context: Context, songId: Long, text: String) {
        prefs(context).edit().putString(songId.toString(), text).apply()
    }

    fun clear(context: Context, songId: Long) {
        prefs(context).edit().remove(songId.toString()).apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun parse(text: String, source: Lyrics.Source): Lyrics {
        val lrc = LyricsParser.parseLrc(text)
        return when {
            lrc.isNotEmpty() -> Lyrics(lrc, true, source)
            else -> Lyrics(LyricsParser.plain(text), false, source)
        }
    }

    private fun fromTag(context: Context, song: Song): Lyrics? = runCatching {
        val uri = Uri.parse(song.uri)
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val tag = Id3.read(stream) ?: return@use null
            when {
                tag.synced.isNotEmpty() -> Lyrics(tag.synced, true, Lyrics.Source.TAG)
                tag.unsynced.isNotBlank() -> Lyrics(
                    LyricsParser.plain(tag.unsynced),
                    false,
                    Lyrics.Source.TAG,
                )
                else -> null
            }
        }
    }.getOrNull()

    private fun fromSidecar(context: Context, song: Song): Lyrics? = runCatching {
        val file = songFile(context, song.id) ?: return@runCatching null
        val sidecar = File(file.parentFile, file.nameWithoutExtension + ".lrc")
        if (!sidecar.isFile) return@runCatching null
        parse(sidecar.readText(), Lyrics.Source.SIDECAR)
    }.getOrNull()

    /** مسار الملف على الجهاز — بيستخدم بس عشان نلاقي ملف .lrc جنبه. */
    private fun songFile(context: Context, songId: Long): File? = runCatching {
        val projection = arrayOf(MediaStore.Audio.Media.DATA)
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            "${MediaStore.Audio.Media._ID} = ?",
            arrayOf(songId.toString()),
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(0)?.let { path -> File(path).takeIf { it.isFile } }
            } else {
                null
            }
        }
    }.getOrNull()
}

/** قراءة LRC: [mm:ss.xx] قبل كل سطر، وأكتر من وقت للسطر الواحد. */
object LyricsParser {

    private val stamp = Regex("""\[(\d{1,2}):(\d{1,2})(?:[.:](\d{1,3}))?]""")

    fun parseLrc(text: String): List<LyricLine> {
        val out = mutableListOf<LyricLine>()
        text.lineSequence().forEach { raw ->
            val matches = stamp.findAll(raw).toList()
            if (matches.isEmpty()) return@forEach
            val body = raw.substring(matches.last().range.last + 1).trim()
            if (body.isEmpty()) return@forEach
            matches.forEach { m ->
                val minutes = m.groupValues[1].toLongOrNull() ?: return@forEach
                val seconds = m.groupValues[2].toLongOrNull() ?: return@forEach
                val frac = m.groupValues[3]
                val millis = when (frac.length) {
                    0 -> 0L
                    1 -> frac.toLong() * 100
                    2 -> frac.toLong() * 10
                    else -> frac.take(3).toLong()
                }
                out += LyricLine(minutes * 60_000 + seconds * 1_000 + millis, body)
            }
        }
        return out.sortedBy { it.timeMs }
    }

    fun plain(text: String): List<LyricLine> =
        text.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { LyricLine(0L, it) }
}

/** قراءة تاجات ID3v2 اللي فيها كلمات (USLT غير متزامن، SYLT متزامن). */
object Id3 {

    data class Result(val unsynced: String, val synced: List<LyricLine>)

    fun read(stream: InputStream): Result? {
        val header = ByteArray(10)
        if (stream.read(header) != 10) return null
        if (header[0] != 'I'.code.toByte() || header[1] != 'D'.code.toByte() || header[2] != '3'.code.toByte()) {
            return null
        }
        val major = header[3].toInt() and 0xFF
        if (major < 3) return null
        val size = syncSafe(header, 6)
        if (size <= 0 || size > 4 * 1024 * 1024) return null
        val tag = ByteArray(size)
        var read = 0
        while (read < size) {
            val n = stream.read(tag, read, size - read)
            if (n <= 0) break
            read += n
        }
        if (read < 20) return null

        var pos = 0
        // extended header
        if ((header[5].toInt() and 0x40) != 0) {
            val ext = if (major == 4) syncSafe(tag, 0) else beInt(tag, 0) + 4
            pos += ext.coerceAtLeast(0)
        }

        var unsynced = ""
        val synced = mutableListOf<LyricLine>()
        while (pos + 10 <= read) {
            val id = String(tag, pos, 4, Charsets.ISO_8859_1)
            if (id.isBlank() || id[0] == '\u0000') break
            val frameSize = if (major == 4) syncSafe(tag, pos + 4) else beInt(tag, pos + 4)
            val bodyStart = pos + 10
            if (frameSize <= 0 || bodyStart + frameSize > read) break
            when (id) {
                "USLT" -> {
                    val text = readText(tag, bodyStart, frameSize, skip = 4)
                    if (text.isNotBlank()) unsynced = text
                }
                "SYLT" -> {
                    synced += readSynced(tag, bodyStart, frameSize)
                }
            }
            pos = bodyStart + frameSize
        }
        if (unsynced.isBlank() && synced.isEmpty()) return null
        return Result(unsynced, synced)
    }

    private fun readSynced(tag: ByteArray, start: Int, size: Int): List<LyricLine> {
        val encoding = tag[start].toInt() and 0xFF
        var pos = start + 6 // encoding + language + timestamp format + content type
        val descEnd = terminator(tag, pos, start + size, encoding)
        pos = descEnd
        val out = mutableListOf<LyricLine>()
        while (pos < start + size) {
            val textEnd = terminator(tag, pos, start + size, encoding)
            val text = decode(tag, pos, textEnd, encoding).trim()
            var timePos = textEnd
            if (encoding == 1 || encoding == 2) timePos += 2 else timePos += 1
            if (timePos + 4 > start + size) break
            val time = beInt(tag, timePos)
            if (text.isNotEmpty()) out += LyricLine(time.toLong(), text)
            pos = timePos + 4
        }
        return out.sortedBy { it.timeMs }
    }

    private fun readText(tag: ByteArray, start: Int, size: Int, skip: Int): String {
        val encoding = tag[start].toInt() and 0xFF
        var pos = start + skip
        val descEnd = terminator(tag, pos, start + size, encoding)
        val textStart = descEnd + if (encoding == 1 || encoding == 2) 2 else 1
        if (textStart >= start + size) return ""
        return decode(tag, textStart, start + size, encoding).trim()
    }

    /** بيرجّع مكان آخر بايت في الوصف (قبل النول). */
    private fun terminator(tag: ByteArray, from: Int, limit: Int, encoding: Int): Int {
        var i = from
        if (encoding == 1 || encoding == 2) {
            while (i + 1 < limit) {
                if (tag[i].toInt() == 0 && tag[i + 1].toInt() == 0) return i + 1
                i += 2
            }
        } else {
            while (i < limit) {
                if (tag[i].toInt() == 0) return i
                i++
            }
        }
        return limit - 1
    }

    private fun decode(tag: ByteArray, from: Int, to: Int, encoding: Int): String {
        if (to <= from) return ""
        val bytes = tag.copyOfRange(from, to)
        return runCatching {
            when (encoding) {
                0 -> String(bytes, Charsets.ISO_8859_1)
                1 -> if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
                    String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
                } else if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
                    String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
                } else {
                    String(bytes, Charsets.UTF_16)
                }
                2 -> String(bytes, Charsets.UTF_16BE)
                else -> String(bytes, Charsets.UTF_8)
            }
        }.getOrDefault("")
    }

    private fun syncSafe(data: ByteArray, at: Int): Int =
        ((data[at].toInt() and 0x7F) shl 21) or
            ((data[at + 1].toInt() and 0x7F) shl 14) or
            ((data[at + 2].toInt() and 0x7F) shl 7) or
            (data[at + 3].toInt() and 0x7F)

    private fun beInt(data: ByteArray, at: Int): Int =
        ((data[at].toInt() and 0xFF) shl 24) or
            ((data[at + 1].toInt() and 0xFF) shl 16) or
            ((data[at + 2].toInt() and 0xFF) shl 8) or
            (data[at + 3].toInt() and 0xFF)
}
