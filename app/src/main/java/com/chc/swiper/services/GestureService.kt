package com.chc.swiper.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.annotation.SuppressLint
import android.app.Instrumentation
import android.graphics.Path
import android.os.Build
import android.os.SystemClock
import android.util.DisplayMetrics
import android.util.Log
import android.view.MotionEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.chc.swiper.utils.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.reflect.InvocationTargetException

class GestureService : AccessibilityService() {
    // 协程控制相关
    private val scope = MainScope()
    private var swipeJob: Job? = null

    // 手势参数配置
    private val swipeParams = object {
        val duration = 500L     // 单次滑动持续时间
        val startYRatio = 0.8f  // 起始点Y轴位置（屏幕高度的80%）
        val endYRatio = 0.2f    // 结束点Y轴位置（屏幕高度的20%）
    }

    companion object {
        private var instance: GestureService? = null

        // 对外暴露控制方法
        fun startAutoSwipe() {
            instance?.startSwiping()
        }

        fun stopAutoSwipe() {
            instance?.stopSwiping()
        }
    }

    override fun onServiceConnected() {
        instance = this
    }

    private fun startSwiping() {
        stopSwiping()
        val delayTime = PreferenceManager.getDelayTime(this@GestureService)

        swipeJob = scope.launch {
            while (isActive) {
                delay(delayTime * 1000L)
                performSingleSwipe()
            }
        }
    }

    private suspend fun performSingleSwipe() {
        try {
            val metrics = resources.displayMetrics
            val path = Path().apply {
                moveTo(
                    metrics.widthPixels / 2f,
                    metrics.heightPixels * swipeParams.startYRatio
                )
                lineTo(
                    metrics.widthPixels / 2f,
                    metrics.heightPixels * swipeParams.endYRatio
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                withContext(Dispatchers.Main) {
                    GestureDescription.Builder()
                        .addStroke(
                            GestureDescription.StrokeDescription(
                                path,
                                0,
                                swipeParams.duration
                            )
                        )
                        .build()
                        .also { dispatchGesture(it, null, null) }
                }
            } else {
                Toast.makeText(
                    this@GestureService,
                    "低版本(安卓 7.0 以下)手势执行失败",
                    Toast.LENGTH_SHORT
                ).show()
                // 在安卓 7.0 以下版本运行
//                legacySwipe(metrics)
            }
        } catch (e: Exception) {
            Log.e("GestureService", "手势执行失败: ${e.localizedMessage}")
        }
    }

    @SuppressLint("DiscouragedPrivateApi")
    private suspend fun legacySwipe(metrics: DisplayMetrics) {
        try {
            val startX = metrics.widthPixels / 2
            val startY = (metrics.heightPixels * swipeParams.startYRatio).toInt()
            val endY = (metrics.heightPixels * swipeParams.endYRatio).toInt()

            // 事件时间基准
            val downTime = SystemClock.uptimeMillis()
            var eventTime = downTime
            val timeIncrement = 20L
            val stepCount = (swipeParams.duration / timeIncrement).toInt()
            val yStep = (endY - startY) / stepCount.toFloat()

            // 创建触摸事件序列
            val events = arrayListOf<MotionEvent>().apply {
                // ACTION_DOWN
                add(
                    MotionEvent.obtain(
                        downTime,
                        eventTime,
                        MotionEvent.ACTION_DOWN,
                        startX.toFloat(),
                        startY.toFloat(),
                        0
                    )
                )

                repeat(stepCount) { i ->
                    eventTime += 20L
                    add(
                        MotionEvent.obtain(
                            downTime,
                            eventTime,
                            MotionEvent.ACTION_MOVE,
                            startX.toFloat(),
                            startY + yStep * (i + 1),
                            0
                        )
                    )
                }

                // ACTION_UP
                eventTime += 20L
                add(
                    MotionEvent.obtain(
                        downTime,
                        eventTime,
                        MotionEvent.ACTION_UP,
                        startX.toFloat(),
                        endY.toFloat(),
                        0
                    )
                )
            }

            events.forEach { event ->
                injectViaInstrumentation(event)
                event.recycle()
            }
        } catch (e: Exception) {
            val errorMsg = when {
                e is InvocationTargetException -> {
                    // 获取被反射方法抛出的实际异常
                    "底层异常: ${e.targetException?.message ?: "未知原因"}"
                }

                else -> "反射错误: ${e.javaClass.simpleName} - ${e.message}"
            }

            Toast.makeText(this@GestureService, "低版本手势执行失败", Toast.LENGTH_SHORT).show()
            Log.e("GestureService", "错误详情: $errorMsg\n${e.stackTraceToString()}")
        }
    }

    private suspend fun injectViaInstrumentation(event: MotionEvent) {
        try {
            withContext(Dispatchers.IO) {
                Instrumentation().apply {
                    sendPointerSync(event)
                }
            }
        } catch (e: Exception) {
            Log.e("GestureService", "Instrumentation 注入失败: ${e.message}")
        }
    }

    private fun stopSwiping() {
        swipeJob?.cancel()
        swipeJob = null
    }

    override fun onDestroy() {
        scope.cancel()
        instance = null
        swipeJob = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}
}
