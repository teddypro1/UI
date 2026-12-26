package com.teddy.ui.design.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.teddy.ui.design.system.LocalStatusBarColorSetter

@Composable
fun StatusBarDemoScreen() {
    val statusBarColor = remember {
        mutableStateOf(Color(0xFFFFC0CB))
    }

    CompositionLocalProvider(
        LocalStatusBarColorSetter provides { color ->
            statusBarColor.value = color
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(statusBarColor.value)
            )

            Box(Modifier.safeDrawingPadding()) {
                StatusBarDemoNavigation()
            }
        }
    }
}
