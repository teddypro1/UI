package com.teddy.ui.design.screens.pages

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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

        val view = LocalView.current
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
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .background(Color(0xFF333333), CircleShape)
                    .border(2.dp, Color(0xFF777777), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = elapsedTimeNs.value?.let {
                        String.format(Locale.US, "%.3f ms", it / 1_000_000.0)
                    } ?: "",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 24.sp
                    )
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
        }
        Box(Modifier.padding(top = 16.dp))
    }
}
