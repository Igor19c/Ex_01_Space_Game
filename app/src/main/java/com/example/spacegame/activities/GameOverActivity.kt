package com.example.spacegame.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import com.example.spacegame.db.Record
import com.example.spacegame.db.RecordManager
import com.example.spacegame.databinding.ActivityGameOverBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng

class GameOverActivity : BaseActivity() {

    private lateinit var binding: ActivityGameOverBinding
    private lateinit var name: String
    private var location = LatLng(32.0853, 34.7818) // Default: Tel Aviv
    private lateinit var fusedLocationClient: FusedLocationProviderClient


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameOverBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hideSystemBars(binding.root)

        val score = intent.getIntExtra("SCORE", 0)
        val odometer = intent.getStringExtra("DISTANCE")
        binding.scoreTextView.text = "Score: $score"
        binding.timeTextView.text = "Distance: $odometer"

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        requestLocationUpdate()

        binding.saveBtn.setOnClickListener {
            name = binding.recordField.text.toString().ifEmpty { "Anonymous" }
            saveRecord(score, odometer ?: "0m", location)
        }
    }

    private fun requestLocationUpdate() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                1000
            )
        } else {
            fetchCurrentLocation()
        }
    }

    private fun fetchCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { fusedLocation ->
                    if (fusedLocation != null) {
                        location = LatLng(fusedLocation.latitude, fusedLocation.longitude)
                    }
                }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1000 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchCurrentLocation()
        }
    }

    fun saveRecord(score: Int, odometer: String, location: LatLng) {
        RecordManager.getInstance().addRecord(Record(name, score, odometer, location))

        val intent = Intent(this, TopScoreActivity::class.java)
        startActivity(intent)
        finish()
    }
}
