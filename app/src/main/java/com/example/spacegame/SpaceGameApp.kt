package com.example.spacegame

import android.app.Application

class SpaceGameApp : Application() {

    override fun onCreate() {
        super.onCreate()

        EffectManager.init(this)
    }
}