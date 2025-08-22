package com.chc.swiper.utils

import android.content.Context
import androidx.core.content.edit

object PreferenceManager {
    private const val PREFS_NAME = "floating_window_prefs"
    private const val KEY_DELAY_TIME = "delay_time"

    fun getDelayTime(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_DELAY_TIME, 5) // 默认5秒
    }

    fun saveDelayTime(context: Context, time: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putInt(KEY_DELAY_TIME, time) }
    }
}
