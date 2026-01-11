package com.example.spacegame.activities

import android.content.Intent
import android.os.Bundle
import com.example.spacegame.db.Record
import com.example.spacegame.fragments.FragmentList
import com.example.spacegame.fragments.FragmentMap
import com.example.spacegame.interfaces.RecordListener
import com.example.spacegame.R
import com.example.spacegame.databinding.ActivityTopScoresBinding

class TopScoreActivity : BaseActivity(), RecordListener {
    private lateinit var binding: ActivityTopScoresBinding
    private val fragmentList = FragmentList()
    private val fragmentMap = FragmentMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTopScoresBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hideSystemBars(binding.root)

        fragmentList.setListener(this)

        binding.backBtn.setOnClickListener {
            val intent = Intent(this, StartMenuActivity::class.java)
            startActivity(intent)
            finish()
        }

        supportFragmentManager.beginTransaction()
            .add(R.id.scoreListFrame, fragmentList)
            .add(R.id.mapFrame, fragmentMap)
            .commit()
    }

    override fun onRecordClick(record: Record, position: Int) {
        fragmentMap.zoomToLocation(record.location.latitude, record.location.longitude, record.name)
    }

}
