package com.example.spacegame.db

import com.google.android.gms.maps.model.LatLng

data class Record(
    var name: String,
    var score: Int,
    var odometer: String,
    var location: LatLng
)


