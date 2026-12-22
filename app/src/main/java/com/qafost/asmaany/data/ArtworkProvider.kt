package com.qafost.asmaany.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import java.io.FileNotFoundException
import java.io.IOException

/**
 * بيخدم صورة الغلاف المدمجة جوه ملف الأغنية كـ content:// URI.
 *
 * ليه؟ لأن نظام أندرويد (شاشة القفل والإشعار) بيطلب الصورة من URI،
 * وملف الأغنية نفسه مش صورة. فبنعمل URI خاص بينا بيستخرج الغلاف من الملف وقت الطلب.
 */
class ArtworkProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val context = context ?: throw FileNotFoundException("no context")
        val songId = uri.lastPathSegment?.toLongOrNull()
            ?: throw FileNotFoundException("bad artwork uri: $uri")

        val bytes = readEmbeddedPicture(context, songId)
            ?: throw FileNotFoundException("no embedded artwork for song $songId")

        val pipe = ParcelFileDescriptor.createReliablePipe()
        Thread {
            try {
                ParcelFileDescriptor.AutoCloseOutputStream(pipe[1]).use { it.write(bytes) }
            } catch (_: IOException) {
                // القارئ قفل الأنبوبة بدري، مفيش حاجة نعملها.
            }
        }.start()
        return pipe[0]
    }

    private fun readEmbeddedPicture(context: Context, songId: Long): ByteArray? {
        // الغلاف المخصّص الأول (لو موجود) عشان الإشعار وشاشة القفل يشوفوه كمان.
        val custom = CoverStore.fileFor(context, songId)
        if (custom.isFile) {
            runCatching { return custom.readBytes() }
        }
        val songUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, songId)
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, songUri)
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

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ) = null

    override fun getType(uri: Uri): String = "image/jpeg"

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    companion object {
        const val AUTHORITY = "com.qafost.asmaany.artwork"

        fun uriFor(songId: Long): Uri = Uri.parse("content://$AUTHORITY/art/$songId")
    }
}
