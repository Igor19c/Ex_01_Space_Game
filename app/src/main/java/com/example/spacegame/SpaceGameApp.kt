package com.example.spacegame

import android.app.Application
import com.example.spacegame.db.RecordManager
import com.example.spacegame.utils.EffectManager

class SpaceGameApp : Application() {

    override fun onCreate() {
        super.onCreate()

        EffectManager.init(this)
        RecordManager.init(this)
    }
}