package com.teddy.ui.design.screens.pages

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.teddy.ui.design.screens.AdvancedShapePreview
import com.teddy.ui.design.screens.CircleDesignController
import com.teddy.ui.design.screens.CircleDesignSettings
import com.teddy.ui.design.system.ConfigureSystemBars
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun FirstStatusBarPage(
    isOpen: Boolean,
    onOpen: (Long) -> Unit = {},
    startTimeNs: Long = 0L
) {
    if (isOpen) {
        ConfigureSystemBars()

        val context = LocalContext.current
        val view = LocalView.current
        val preferences = remember {
            context.getSharedPreferences("circle_design_page_1", Context.MODE_PRIVATE)
        }
        val defaultSettings = CircleDesignSettings()
        val settings = remember {
            mutableStateOf(
                CircleDesignSettings(
                    shapeWidth = preferences.getInt("shapeWidth", preferences.getInt("circleSize", defaultSettings.shapeWidth)),
                    shapeHeight = preferences.getInt("shapeHeight", preferences.getInt("circleSize", defaultSettings.shapeHeight)),
                    sides = preferences.getInt("sides", defaultSettings.sides),
                    cornerRadius = preferences.getInt("cornerRadius", defaultSettings.cornerRadius),
                    rotation = preferences.getInt("rotation", defaultSettings.rotation),
                    starDepth = preferences.getInt("starDepth", defaultSettings.starDepth),
                    backgroundColor = preferences.getLong("backgroundColor", defaultSettings.backgroundColor),
                    borderColor = preferences.getLong("borderColor", defaultSettings.borderColor),
                    borderWidth = preferences.getInt("borderWidth", defaultSettings.borderWidth),
                    textColor = preferences.getLong("textColor", defaultSettings.textColor),
                    fontSize = preferences.getInt("fontSize", defaultSettings.fontSize)
                )
            )
        }
        val elapsedTimeNs = remember(startTimeNs) { mutableStateOf<Long?>(null) }
        val hasRecordedDraw = remember(startTimeNs) { AtomicBoolean(false) }
        val previewScale = remember { mutableStateOf(1f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()

                    if (hasRecordedDraw.compareAndSet(false, true)) {
                        val endTimeNs = System.nanoTime()
                        view.post {
                            elapsedTimeNs.value = endTimeNs - startTimeNs
                        }
                    }
                }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.42f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF171717))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                previewScale.value =
                                    (previewScale.value * zoom).coerceIn(0.35f, 3f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AdvancedShapePreview(
                        settings = settings.value,
                        text = elapsedTimeNs.value?.let {
                            String.format(Locale.US, "%.3f ms", it / 1_000_000.0)
                        } ?: "",
                        modifier = Modifier.graphicsLayer {
                            scaleX = previewScale.value
                            scaleY = previewScale.value
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.58f)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    CircleDesignController(
                        settings = settings.value,
                        onSettingsChange = { settings.value = it },
                        onSave = {
                            preferences.edit()
                                .putInt("shapeWidth", settings.value.shapeWidth)
                                .putInt("shapeHeight", settings.value.shapeHeight)
                                .putInt("sides", settings.value.sides)
                                .putInt("cornerRadius", settings.value.cornerRadius)
                                .putInt("rotation", settings.value.rotation)
                                .putInt("starDepth", settings.value.starDepth)
                                .putLong("backgroundColor", settings.value.backgroundColor)
                                .putLong("borderColor", settings.value.borderColor)
                                .putInt("borderWidth", settings.value.borderWidth)
                                .putLong("textColor", settings.value.textColor)
                                .putInt("fontSize", settings.value.fontSize)
                                .apply()
                        },
                        onReset = {
                            settings.value = defaultSettings
                            preferences.edit().clear().apply()
                            previewScale.value = 1f
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .background(Color(0xFF333333), RoundedCornerShape(8.dp))
                .clickable { onOpen(System.nanoTime()) }
                .padding(horizontal = 32.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                text = "Page 1",
                style = TextStyle(color = Color.White)
            )
        }
        Box(Modifier.padding(top = 16.dp))
    }
}
