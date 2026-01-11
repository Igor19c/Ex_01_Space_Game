package com.example.spacegame.interfaces

interface GameListener {
    fun onUpdateScore(score: Int)
    fun onUpdateDistance(distance: Int)
    fun onEndGame(odometer: String, score: Int, gameOverSound: Int)
    fun onCellUpdate(row: Int, col: Int, drawableRes: Int?, isVisible: Boolean, isAnimated: Boolean)
    fun onLivesUpdate(lives: Int)
    fun onPlaySound(soundRes: Int)
    fun onVibrate(duration: Long)
    fun onShowToast(message: String)
}