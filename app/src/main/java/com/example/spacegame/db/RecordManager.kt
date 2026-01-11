package com.example.spacegame.db

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson

import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken

class RecordManager(context: Context) {


    companion object {

        @Volatile
        private var instance: RecordManager? = null

        fun init(context: Context): RecordManager {
            return instance ?: synchronized(this) {
                instance ?: RecordManager(context).also { instance = it }
            }
        }

        fun getInstance(): RecordManager {
            return instance ?: throw IllegalStateException(
                "RecordManager must be initialized by calling init(context) before use."
            )
        }
    }

    private val SP_FILE: String = "MyDBFile"

    private var sharedPreferences: SharedPreferences =
        context.getSharedPreferences(SP_FILE, MODE_PRIVATE)

    fun getTopRecords(): List<Record> {
        val json = sharedPreferences.getString(SP_FILE, null) ?: return emptyList()
        val type = object : TypeToken<List<Record>>() {}.type
        return Gson().fromJson(json, type)
    }

    fun addRecord(newRecord: Record) {
        val currentRecords = getTopRecords().toMutableList()
        currentRecords.add(newRecord)

        currentRecords.sortByDescending { it.score }
        val topTen = currentRecords.take(10)
        val json = Gson().toJson(topTen)
        sharedPreferences.edit { putString(SP_FILE, json) }
    }

}