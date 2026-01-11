package com.example.spacegame.activities

import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import com.example.spacegame.utils.AccSensorApi
import com.example.spacegame.utils.AccSensorCallBack
import com.example.spacegame.utils.EffectManager
import com.example.spacegame.GameManager
import com.example.spacegame.interfaces.GameListener
import com.example.spacegame.databinding.ActivityGameBinding
import com.example.spacegame.R

class GameActivity : BaseActivity(), GameListener {

    private lateinit var binding: ActivityGameBinding
    private lateinit var gameMap: Array<Array<ImageView>>
    private lateinit var hearts: List<ImageView>
    private lateinit var accSensorApi: AccSensorApi
    private val effectManager = EffectManager.getInstance()
    private var gameMode: Int? = GameManager.GAME_TYPE_BUTTONS
    private var gameSpeed: Long? = GameManager.GAME_SPEED_SLOW


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hideSystemBars(binding.root)

        mapInit()
        heartsInit()

        GameManager.init(this)

        val bundle = intent.getBundleExtra("BUNDLE")
        gameMode = bundle?.getInt(GameManager.GAME_TYPE_KEY)
        gameSpeed = bundle?.getLong(GameManager.GAME_SPEED_KEY)

        if (gameMode == GameManager.GAME_TYPE_SENSORS) {
            accSensorApi = AccSensorApi(this, object : AccSensorCallBack {
                override fun data(x: Float, y: Float, z: Float) {
                    if (x > 2) GameManager.getInstance().moveShip(-1)
                    if (x < -2) GameManager.getInstance().moveShip(1)
                }
            })
            binding.btnContainer.visibility = View.GONE
        } else {
            setupClickListeners()
        }

        GameManager.getInstance().startGame(gameSpeed!!)
        effectManager.setupVideoBackground(binding)
        effectManager.playBackgroundMusic(0.5f)
    }

    override fun onPause() {
        super.onPause()
        GameManager.getInstance().pauseGame()
        effectManager.pauseBackgroundMusic()
        binding.mainVideoBackground.pause()
        if (gameMode == GameManager.GAME_TYPE_SENSORS) accSensorApi.stop()
    }

    override fun onResume() {
        super.onResume()
        GameManager.getInstance().resumeGame()
        binding.mainVideoBackground.start()
        effectManager.resumeBackgroundMusic()
        if (gameMode == GameManager.GAME_TYPE_SENSORS) accSensorApi.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        effectManager.stopBackgroundMusic()
        GameManager.getInstance().destroyGame()
    }

    private fun heartsInit() {
        hearts = listOf(binding.life1, binding.life2, binding.life3)
    }

    fun mapInit() {
        gameMap = arrayOf(
            arrayOf(binding.cell00, binding.cell01, binding.cell02, binding.cell03, binding.cell04),
            arrayOf(binding.cell10, binding.cell11, binding.cell12, binding.cell13, binding.cell14),
            arrayOf(binding.cell20, binding.cell21, binding.cell22, binding.cell23, binding.cell24),
            arrayOf(binding.cell30, binding.cell31, binding.cell32, binding.cell33, binding.cell34),
            arrayOf(binding.cell40, binding.cell41, binding.cell42, binding.cell43, binding.cell44),
            arrayOf(binding.cell50, binding.cell51, binding.cell52, binding.cell53, binding.cell54),
            arrayOf(binding.cell60, binding.cell61, binding.cell62, binding.cell63, binding.cell64)
        )
    }

    private fun setupClickListeners() {
        binding.leftBtn.setOnClickListener { GameManager.getInstance().moveShip(-1) }
        binding.rightBtn.setOnClickListener { GameManager.getInstance().moveShip(1) }
    }


    override fun onCellUpdate(row: Int, col: Int, drawableRes: Int?, isVisible: Boolean, isAnimated: Boolean) {
        val cell = gameMap[row][col]
        if (drawableRes != null) {
            cell.setImageResource(drawableRes)
            if (isAnimated) {
                (cell.drawable as? AnimationDrawable)?.start()
            }
        } else {
            (cell.drawable as? AnimationDrawable)?.stop()
        }
        cell.visibility = if (isVisible) View.VISIBLE else View.INVISIBLE
    }

    override fun onLivesUpdate(lives: Int) {
        val redHeart = R.drawable.ic_heart_red
        val whiteHeart = R.drawable.ic_heart_white
        for (i in hearts.indices) {
            hearts[i].setImageResource(if (lives >= i + 1) redHeart else whiteHeart)
        }
    }

    override fun onUpdateScore(score: Int) {
        binding.numberScore.text = String.format("%02d", score)
    }

    override fun onUpdateDistance(distance: Int) {
        binding.distance.text = String.format(distance.toString() + "m")
    }

    override fun onPlaySound(soundRes: Int) {
        effectManager.playSoundEffect(soundRes)
    }

    override fun onVibrate(duration: Long) {
        effectManager.makeVibration(duration)
    }

    override fun onShowToast(message: String) {
        effectManager.toast(message)
    }

    override fun onEndGame(odometer: String, score: Int, gameOverSound: Int) {
        effectManager.stopBackgroundMusic()
        effectManager.playSoundEffect(gameOverSound)
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, GameOverActivity::class.java)
            intent.putExtra("SCORE", score)
            intent.putExtra("DISTANCE", odometer)
            startActivity(intent)
            finish()
        }, 600)
    }
}