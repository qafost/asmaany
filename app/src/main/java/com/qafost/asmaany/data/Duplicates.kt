package com.qafost.asmaany.data

/** مجموعة أغاني شبه بعض (نفس الاسم والفنان) — غالبًا نفس الأغنية بأكتر من ملف. */
data class DuplicateGroup(val title: String, val artist: String, val songs: List<Song>)

/** بيلاقي المكرر بمقارنة الاسم والفنان بعد تنظيف النص العربي. */
fun findDuplicates(songs: List<Song>): List<DuplicateGroup> = songs
    .groupBy { ArabicText.normalize(it.displayTitle) to ArabicText.normalize(it.displayArtist) }
    .filter { it.value.size > 1 }
    .map { (key, group) ->
        DuplicateGroup(
            title = group.first().displayTitle.ifBlank { key.first },
            artist = group.first().displayArtist,
            songs = group.sortedBy { it.durationMs },
        )
    }
    .sortedByDescending { it.songs.size }
