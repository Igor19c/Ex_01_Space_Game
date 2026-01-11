package com.example.spacegame.utils

import android.app.Application
import android.content.Context
import android.content.Context.VIBRATOR_SERVICE
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.annotation.RawRes
import com.example.spacegame.R
import com.example.spacegame.databinding.ActivityGameBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference


class EffectManager private constructor(context: Context) {

    companion object {

        @Volatile
        private var instance: EffectManager? = null

        fun init(application: Application) {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null) {
                        instance = EffectManager(application)
                    }
                }
            }
        }

        fun getInstance(): EffectManager {
            return instance ?: throw kotlin.IllegalStateException(
                "EffectManager must be initialized by calling init(context) before use."
            )
        }

        const val DURATION: Long = 1000


        private var backgroundMusicPlayer: MediaPlayer? = null

        @RawRes
        private val gameBackgroundVideo = R.raw.bck_space_game_video

        @RawRes
        private val gameBackgroundMusic = R.raw.sound_game_background

    }

    private val contextRef = WeakReference(context)

    fun setupVideoBackground(binding: ActivityGameBinding) {
        val context = contextRef.get() ?: return
        val uri = Uri.parse("android.resource://${context.packageName}/${gameBackgroundVideo}")

        binding.mainVideoBackground.setVideoURI(uri)
        binding.mainVideoBackground.setOnPreparedListener { mp ->
            mp.isLooping = true
            mp.setVolume(0f, 0f)
        }
        binding.mainVideoBackground.start()
    }

    fun toast(msg: String) {
        val context = contextRef.get() ?: return

        val toast = Toast.makeText(context, msg, Toast.LENGTH_LONG)
        toast.show()

        CoroutineScope(Dispatchers.Main).launch {
            delay(DURATION)
            toast.cancel()
        }
    }

    fun makeVibration(durationMillis: Long) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = contextRef.get()
                ?.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION") contextRef.get()
                ?.getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val vibrationEffect =
                    VibrationEffect.createOneShot(durationMillis, VibrationEffect.DEFAULT_AMPLITUDE)
                vibrator.vibrate(vibrationEffect)
            } else {
                @Suppress("DEPRECATION") vibrator.vibrate(durationMillis)
            }
        }
    }

    fun playSoundEffect(soundResourceId: Int) {
        val mediaPlayer = MediaPlayer.create(contextRef.get(), soundResourceId)
        mediaPlayer.setOnCompletionListener { mp ->
            mp.release()
        }
        mediaPlayer.start()
    }

    fun playBackgroundMusic(volume: Float = 1.0f) {
        backgroundMusicPlayer?.release()
        backgroundMusicPlayer = MediaPlayer.create(contextRef.get(), gameBackgroundMusic)
        backgroundMusicPlayer?.isLooping = true
        backgroundMusicPlayer?.setVolume(volume, volume)
        backgroundMusicPlayer?.start()
    }

    fun pauseBackgroundMusic() {
        if (backgroundMusicPlayer?.isPlaying == true) {
            backgroundMusicPlayer?.pause()
        }
    }

    fun resumeBackgroundMusic() {
        if (backgroundMusicPlayer?.isPlaying == false) {
            backgroundMusicPlayer?.start()
        }
    }

    fun stopBackgroundMusic() {
        backgroundMusicPlayer?.stop()
        backgroundMusicPlayer?.release()
        backgroundMusicPlayer = null
    }
}