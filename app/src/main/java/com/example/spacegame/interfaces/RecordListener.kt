package com.example.spacegame.interfaces

import com.example.spacegame.db.Record

interface RecordListener {
    fun onRecordClick(record: Record, position: Int)
}