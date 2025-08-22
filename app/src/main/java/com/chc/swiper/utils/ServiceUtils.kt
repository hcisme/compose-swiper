package com.chc.swiper.utils

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.chc.swiper.services.FloatingWindowService

object FloatingWindowManager {
    var intent: Intent? = null

    fun start(context: Context) {
        intent = Intent(context, FloatingWindowService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (e: SecurityException) {
            Log.e("@@ Service", "启动服务失败: ${e.message}")
        }
    }

    fun stop(context: Context) {
        context.stopService(intent)
        intent = null
    }
}
