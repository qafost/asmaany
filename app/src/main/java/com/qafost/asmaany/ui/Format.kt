package com.qafost.asmaany.ui

import java.util.Locale

/** 3:07 / 1:02:45 */
fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

/** 12 أغنية */
fun formatSongCount(count: Int): String = when {
    count == 1 -> "أغنية واحدة"
    count == 2 -> "أغنيتين"
    count in 3..10 -> "$count أغاني"
    else -> "$count أغنية"
}
