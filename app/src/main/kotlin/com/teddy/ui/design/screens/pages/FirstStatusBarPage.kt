package com.teddy.ui.design.screens.pages

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                    circleSize = preferences.getInt("circleSize", defaultSettings.circleSize),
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
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(settings.value.circleSize.dp)
                        .background(Color(settings.value.backgroundColor), CircleShape)
                        .then(
                            if (settings.value.borderWidth > 0) {
                                Modifier.border(
                                    settings.value.borderWidth.dp,
                                    Color(settings.value.borderColor),
                                    CircleShape
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    BasicText(
                        text = elapsedTimeNs.value?.let {
                            String.format(Locale.US, "%.3f ms", it / 1_000_000.0)
                        } ?: "",
                        style = TextStyle(
                            color = Color(settings.value.textColor),
                            fontSize = settings.value.fontSize.sp
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            ) {
                CircleDesignController(
                    settings = settings.value,
                    onSettingsChange = { settings.value = it },
                    onSave = {
                        preferences.edit()
                            .putInt("circleSize", settings.value.circleSize)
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
                    }
                )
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
        }\n        Box(Modifier.padding(top = 16.dp))
    }
}
