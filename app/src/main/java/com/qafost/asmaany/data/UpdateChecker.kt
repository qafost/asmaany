package com.qafost.asmaany.data

import android.os.Build
import com.qafost.asmaany.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** معلومات إصدار أحدث موجود على GitHub. */
data class UpdateInfo(
    val version: String,
    val apkUrl: String,
    val notes: String,
)

/**
 * بيبص على آخر إصدار على GitHub ويقارنه بالنسخة المسطّبة.
 * الفحص بس — مفيش أي تنزيل من غير ما المستخدم يدوس.
 */
object UpdateChecker {

    private const val LATEST =
        "https://api.github.com/repos/qafost/asmaany/releases/latest"

    suspend fun check(): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(LATEST).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Asmaany/${BuildConfig.VERSION_NAME}")
                connectTimeout = 10_000
                readTimeout = 10_000
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching null
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name").removePrefix("v").trim()
                if (tag.isBlank() || !isNewer(tag, BuildConfig.VERSION_NAME)) return@runCatching null
                val assets = json.optJSONArray("assets")
                var apkUrl = ""
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        if (asset.optString("name").endsWith(".apk")) {
                            apkUrl = asset.optString("browser_download_url")
                            break
                        }
                    }
                }
                if (apkUrl.isBlank()) return@runCatching null
                UpdateInfo(
                    version = tag,
                    apkUrl = apkUrl,
                    notes = json.optString("body").take(400),
                )
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    /** مقارنة نسخ بسيطة: 1.4.1 أحدث من 1.4.0. */
    fun isNewer(candidate: String, current: String): Boolean {
        val a = candidate.split('.').mapNotNull { it.toIntOrNull() }
        val b = current.split('.').mapNotNull { it.toIntOrNull() }
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    /** متاح تسطيب تطبيقات من برّه التطبيق؟ */
    fun canInstall(context: android.content.Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
}
