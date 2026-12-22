package com.qafost.asmaany.data

/** أغنية واحدة من مكتبة التليفون. */
data class Song(
    val id: Long,
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val trackNumber: Int,
    val year: Int,
    val dateAdded: Long,
    /** حجم الملف بالبايت — بيستخدم في عدادات المكتبة. */
    val sizeBytes: Long = 0L,
    val folder: String = "",
) {
    val displayTitle: String get() = cleanName(title, folder)
    /** فاضي لو مش معروف — الواجهة بتخفي السطر بدل ما تكتب <unknown>. */
    val displayArtist: String get() = artist.cleanArtist()
    val displayAlbum: String get() = album.cleanArtist()
}

/** ألبوم مجمّع من أغانيه. */
data class Album(
    val id: Long,
    val name: String,
    val artist: String,
    val songs: List<Song>,
) {
    val artSong: Song? get() = songs.firstOrNull()
}

/** فنان مجمّع من أغانيه. */
data class Artist(
    val name: String,
    val songs: List<Song>,
) {
    val artSong: Song? get() = songs.firstOrNull()
}

/** قائمة تشغيل بيعملها المستخدم بنفسه. */
data class Playlist(
    val id: String,
    val name: String,
    val songIds: List<Long>,
)

/** محطة راديو أونلاين. */
data class RadioStation(
    val id: String,
    val name: String,
    val tagline: String,
    val streamUrl: String,
)


/** أسماء الملفات الخام (زي AUD-20261215-WA0032) مش أسماء أغاني. */
internal fun cleanName(rawTitle: String, folder: String): String {
    var name = rawTitle.trim()
    if (name.isBlank() || name.equals("<unknown>", true)) name = ""
    name = name.substringBeforeLast('.')
    name = name.replace(Regex("(?i)^AUD-?\\d{6,8}(-WA\\d+)?$"), "")
    name = name.replace(Regex("(?i)-WA\\d{3,}$"), "")
    name = name.replace(Regex("(?i)^PTT-\\d{4,}(-WA\\d+)?$"), "")
    name = name.replace('_', ' ').replace(Regex("\\s{2,}"), " ").trim()
    if (name.length < 2) {
        val folderName = folder.trim()
        return if (folderName.isNotBlank() && !folderName.equals("Music", true) &&
            !folderName.equals("Download", true)
        ) {
            folderName
        } else {
            "تسجيل صوتي"
        }
    }
    return name
}

internal fun String.cleanArtist(): String {
    val value = trim()
    return if (value.isBlank() || value.equals("<unknown>", true)) "" else value
}
