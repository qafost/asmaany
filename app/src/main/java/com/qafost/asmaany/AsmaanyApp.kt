package com.qafost.asmaany

import android.app.Application
import com.qafost.asmaany.data.MusicLibrary

class AsmaanyApp : Application() {
    val library: MusicLibrary by lazy { MusicLibrary(this) }

    override fun onCreate() {
        super.onCreate()
        // الإعدادات بتتقرا مرة واحدة قبل أي شاشة.
        com.qafost.asmaany.data.SettingsStore.init(this)
    }
}
