package com.rawatsayang.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.rawatsayang.app.data.model.AppData


class RawatSayangStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): AppData? {
        val json = prefs.getString(KEY_DATA, null) ?: return null
        return runCatching { gson.fromJson(json, AppData::class.java) }.getOrNull()
    }

    fun save(data: AppData) {
        prefs.edit().putString(KEY_DATA, gson.toJson(data)).apply()
    }

    private companion object {
        const val PREFS_NAME = "rawatsayang_store"
        const val KEY_DATA = "app_data"
    }
}
