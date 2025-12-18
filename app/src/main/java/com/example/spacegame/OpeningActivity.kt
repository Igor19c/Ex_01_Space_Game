package com.example.spacegame

import android.content.Intent
import android.os.Bundle
import com.example.spacegame.databinding.ActivityOpeningBinding
import kotlin.jvm.java


class OpeningActivity : BaseActivity() {
    private lateinit var binding: ActivityOpeningBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOpeningBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val score = intent.getIntExtra("SCORE", 0)
        hideSystemBars(binding.root)

        binding.startBtn.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

    }

}