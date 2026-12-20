package com.qafost.asmaany.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * معادل صوتي + تقوية الباس، بيشتغل على جلسة الصوت بتاعة المشغل.
 * الإعدادات بتتحفظ في SharedPreferences من شاشة الإعدادات.
 */
object AudioFx {

    val enabled = MutableStateFlow(false)
    val bassStrength = MutableStateFlow(0)

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var sessionId = 0

    fun attach(id: Int) {
        if (id <= 0) return
        if (id == sessionId && equalizer != null) return
        release()
        sessionId = id
        try {
            equalizer = Equalizer(0, id).apply { this.enabled = AudioFx.enabled.value }
        } catch (_: Exception) {
            equalizer = null
        }
        try {
            bassBoost = BassBoost(0, id).apply { this.enabled = AudioFx.enabled.value }
        } catch (_: Exception) {
            bassBoost = null
        }
        apply()
    }

    fun setEnabled(on: Boolean) {
        enabled.value = on
        apply()
    }

    fun setBass(strength: Int) {
        bassStrength.value = strength.coerceIn(0, 1000)
        apply()
    }

    /** شكل المعادل: بياخد التضخيم بالديسيبل لكل نطاق. */
    fun setBands(levels: FloatArray) {
        val eq = equalizer ?: return
        val count = minOf(eq.numberOfBands.toInt(), levels.size)
        for (band in 0 until count) {
            val range = eq.bandLevelRange
            val millibels = (levels[band] * 100).toInt()
                .coerceIn(range[0].toInt(), range[1].toInt())
            try {
                eq.setBandLevel(band.toShort(), millibels.toShort())
            } catch (_: Exception) {
            }
        }
    }

    private fun apply() {
        try {
            equalizer?.enabled = AudioFx.enabled.value
        } catch (_: Exception) {
        }
        try {
            bassBoost?.apply {
                this.enabled = AudioFx.enabled.value && AudioFx.bassStrength.value > 0
                if (AudioFx.bassStrength.value > 0) {
                    setStrength(AudioFx.bassStrength.value.toShort())
                }
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            equalizer?.release()
        } catch (_: Exception) {
        }
        try {
            bassBoost?.release()
        } catch (_: Exception) {
        }
        equalizer = null
        bassBoost = null
        sessionId = 0
    }
}
