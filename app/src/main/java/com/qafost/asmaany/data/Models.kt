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
    val folder: String = "",
) {
    val displayTitle: String get() = title.ifBlank { "بدون اسم" }
    val displayArtist: String get() = artist.ifBlank { "فنان غير معروف" }
    val displayAlbum: String get() = album.ifBlank { "ألبوم غير معروف" }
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
