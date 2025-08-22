package com.chc.swiper.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.chc.swiper.services.GestureService
import com.chc.swiper.utils.AccessibilityUtils

@Composable
fun FloatingWindowContent(
    onClose: () -> Unit,
    onDrag: (dx: Float, dy: Float) -> Unit
) {
    val context = LocalContext.current
    var isAutoSwipe by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(40.dp)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4F), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        IconButton(
            onClick = {
                if (!AccessibilityUtils.isAccessibilityServiceEnabled(
                        context,
                        GestureService::class.java
                    )
                ) {
                    Toast.makeText(context, "请手动开启无障碍功能", Toast.LENGTH_SHORT).show()
                    AccessibilityUtils.openAccessibilitySettings(context)
                    return@IconButton
                }

                if (isAutoSwipe) {
                    GestureService.stopAutoSwipe()
                } else {
                    GestureService.startAutoSwipe()
                }
                isAutoSwipe = !isAutoSwipe
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = if (isAutoSwipe) Icons.Default.Person else Icons.Default.PlayArrow,
                contentDescription = "关闭",
                tint = MaterialTheme.colorScheme.background
            )
        }
    }
}
