package com.qafost.asmaany

import android.app.Application
import com.qafost.asmaany.data.MusicLibrary

class AsmaanyApp : Application() {
    val library: MusicLibrary by lazy { MusicLibrary(this) }
}
