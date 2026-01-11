package com.example.spacegame.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.example.spacegame.GameManager
import com.example.spacegame.R
import com.example.spacegame.databinding.ActivityStartMenuBinding

class StartMenuActivity : BaseActivity() {
    private lateinit var binding: ActivityStartMenuBinding

    var gameMode = GameManager.GAME_TYPE_BUTTONS
    var gameSpeed = GameManager.GAME_SPEED_SLOW


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStartMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hideSystemBars(binding.root)

        binding.menuBtn.setOnClickListener {
            binding.btnContainer.visibility = if (binding.btnContainer.visibility == View.VISIBLE) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }

        binding.modeChipGroup.check(R.id.chipButtons)
        binding.speedChipGroup.check(R.id.chipSlow)

        binding.modeChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                gameMode = when (checkedIds.first()) {
                    R.id.chipSensors -> GameManager.GAME_TYPE_SENSORS
                    else -> GameManager.GAME_TYPE_BUTTONS
                }
            }
        }

        binding.speedChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                gameSpeed = when (checkedIds.first()) {
                    R.id.chipFast -> GameManager.GAME_SPEED_FAST
                    else -> GameManager.GAME_SPEED_SLOW
                }
            }
        }

        binding.startBtn.setOnClickListener {
            startGame(gameMode, gameSpeed)
        }
        
        binding.topTenBtn.setOnClickListener {
            val intent = Intent(this, TopScoreActivity::class.java)
            startActivity(intent)
        }


    }

    private fun startGame(gameType: Int, gameSpeed: Long) {
        val bundle = Bundle()
        val intent = Intent(this, GameActivity::class.java)
        bundle.putInt(GameManager.Companion.GAME_TYPE_KEY, gameType)
        bundle.putLong(GameManager.Companion.GAME_SPEED_KEY, gameSpeed)
        intent.putExtra("BUNDLE", bundle)
        startActivity(intent)
    }
}