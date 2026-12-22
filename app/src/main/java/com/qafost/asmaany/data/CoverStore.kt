package com.qafost.asmaany.data

import android.content.Context
import android.graphics.BitmapFactory
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * أغلفة مخصّصة بيحددها صاحب المكتبة: صورة من الجهاز أو من رابط.
 * بتتخزن جوه التطبيق مربوطة بمعرّف الأغنية — ملف الأغنية نفسه وتاجاته
 * مش بيتلمسوا خالص.
 */
object CoverStore {

    private const val DIR = "covers"

    private fun dir(context: Context): File =
        File(context.filesDir, DIR).apply { if (!exists()) mkdirs() }

    fun fileFor(context: Context, songId: Long): File = File(dir(context), "$songId.img")

    fun has(context: Context, songId: Long): Boolean = fileFor(context, songId).isFile

    fun bitmap(context: Context, songId: Long) =
        runCatching { BitmapFactory.decodeFile(fileFor(context, songId).absolutePath) }.getOrNull()

    /** يحفظ صورة اختارها المستخدم من التخزين. */
    fun saveFromUri(context: Context, songId: Long, uri: android.net.Uri): Boolean = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            fileFor(context, songId).outputStream().use { output -> input.copyTo(output) }
        } != null
    }.getOrDefault(false)

    /** ينزّل صورة من رابط ويحفظها. بيتنادى من IO دايمًا. */
    fun saveFromUrl(context: Context, songId: Long, url: String): Boolean = runCatching {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Asmaany/1.0")
        }
        try {
            if (connection.responseCode !in 200..299) return false
            connection.inputStream.use { input ->
                fileFor(context, songId).outputStream().use { output -> input.copyTo(output) }
            }
        } finally {
            connection.disconnect()
        }
        // لازم نتأكد إن اللي نزل صورة فعلاً مش صفحة خطأ HTML.
        BitmapFactory.decodeFile(fileFor(context, songId).absolutePath) != null
    }.getOrDefault(false)

    fun clear(context: Context, songId: Long) {
        runCatching { fileFor(context, songId).delete() }
    }
}

/**
 * الأغاني المخفية: بتختفي من المكتبة وملفها بيفضل على التليفون.
 * ده الخيار الافتراضي بدل الحذف النهائي.
 */
object HiddenSongs {

    private const val PREFS = "asmaany_hidden_songs"
    private const val KEY = "ids"

    fun ids(context: Context): Set<Long> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY, emptySet())
            .orEmpty()
        return raw.mapNotNull { it.toLongOrNull() }.toSet()
    }

    fun hide(context: Context, songId: Long) {
        val next = ids(context) + songId
        save(context, next)
    }

    fun unhide(context: Context, songId: Long) {
        val next = ids(context) - songId
        save(context, next)
    }

    private fun save(context: Context, ids: Set<Long>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY, ids.map { it.toString() }.toSet())
            .apply()
    }
}
