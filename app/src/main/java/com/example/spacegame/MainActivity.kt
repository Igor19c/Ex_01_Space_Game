package com.example.spacegame

import android.os.Bundle
import android.widget.ImageView
import com.example.spacegame.databinding.ActivityMainBinding

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var gameMap: Array<Array<ImageView>>
    private lateinit var hearts: List<ImageView>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hideSystemBars(binding.root)

        mapInit()
        heartsInit()

        GameManager.init(gameMap, hearts, EffectManager.getInstance())
        GameManager.getInstance().startGame()

        setupClickListeners()

        EffectManager.getInstance().setupVideoBackground(binding)
        EffectManager.getInstance().playBackgroundMusic(0.5f)
    }


    override fun onPause() {
        super.onPause()
        GameManager.getInstance().pauseGame()
        EffectManager.getInstance().pauseBackgroundMusic()
        binding.mainVideoBackground.pause()
    }

    override fun onResume() {
        super.onResume()
        GameManager.getInstance().resumeGame()
        binding.mainVideoBackground.start()
        EffectManager.getInstance().resumeBackgroundMusic()
    }

    override fun onDestroy() {
        super.onDestroy()
        EffectManager.getInstance().stopBackgroundMusic()
        GameManager.getInstance().destroyGame()
    }

    private fun heartsInit() {
        hearts = listOf(
            binding.life1, binding.life2, binding.life3
        )
    }

    fun mapInit() {
        gameMap = arrayOf(
            arrayOf(binding.cell00, binding.cell01, binding.cell02),
            arrayOf(binding.cell10, binding.cell11, binding.cell12),
            arrayOf(binding.cell20, binding.cell21, binding.cell22),
            arrayOf(binding.cell30, binding.cell31, binding.cell32),
            arrayOf(binding.cell40, binding.cell41, binding.cell42)
        )
    }

    private fun setupClickListeners() {
        binding.leftBtn.setOnClickListener { GameManager.getInstance().moveShip(-1) }
        binding.rightBtn.setOnClickListener { GameManager.getInstance().moveShip(1) }
    }


}




