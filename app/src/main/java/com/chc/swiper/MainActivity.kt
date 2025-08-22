package com.chc.swiper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import com.chc.swiper.ui.theme.SwiperTheme
import com.chc.swiper.utils.FloatingWindowManager
import com.chc.swiper.utils.PreferenceManager
import com.chc.swiper.utils.checkOverlayPermission

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SwiperTheme(
                dynamicColor = false,
                darkTheme = false
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                ) {
                    LazyColumn {
                        items(500) {
                            Text("$it", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    FloatingWindowDemo()
                }
            }
        }
    }

    @Composable
    private fun FloatingWindowDemo() {
        val context = LocalContext.current
        val delayTime by remember { mutableIntStateOf(PreferenceManager.getDelayTime(context)) }
        var inputText by remember { mutableStateOf(delayTime.toString()) }

        Column(Modifier.fillMaxSize()) {
            TextField(
                value = inputText,
                onValueChange = { newValue ->
                    inputText = newValue.filter { it.isDigit() }
                    if (newValue.isNotEmpty()) {
                        PreferenceManager.saveDelayTime(context, inputText.toInt())
                    }
                },
                label = { Text("延迟时间 (秒)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    checkOverlayPermission(context) {
                        if (FloatingWindowManager.intent == null) {
                            FloatingWindowManager.start(context)
                        }
                    }
                }
            ) {
                Text("显示悬浮窗")
            }

            Button(
                onClick = { FloatingWindowManager.stop(context) }
            ) {
                Text("关闭悬浮窗")
            }
        }
    }
}
