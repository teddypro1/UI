package com.teddy.ui.design

import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.teddy.ui.design.system.ConfigureSystemBars

private val LocalStatusBarColorSetter = staticCompositionLocalOf<(Color) -> Unit> {
    { _ -> }
}

/**
 * Call this from the currently visible screen to choose its Status Bar background.
 * The actual Status Bar area is drawn centrally by MainActivity.
 */
@Composable
fun SetStatusBarBackgroundColor(color: Color) {
    val setStatusBarColor = LocalStatusBarColorSetter.current

    SideEffect {
        setStatusBarColor(color)
    }
}

private enum class DemoPage {
    HOME,
    FIRST,
    SECOND
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = AndroidColor.TRANSPARENT,
                darkScrim = AndroidColor.TRANSPARENT,
                detectDarkMode = { resources ->
                    (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                        Configuration.UI_MODE_NIGHT_YES
                }
            )
        )
        setContent {
            val statusBarBackgroundColor = remember {
                mutableStateOf(Color(0xFFFFC0CB))
            }
            val currentPage = remember {
                mutableStateOf(DemoPage.HOME)
            }

            BackHandler(enabled = currentPage.value != DemoPage.HOME) {
                currentPage.value = DemoPage.HOME
            }

            CompositionLocalProvider(
                LocalStatusBarColorSetter provides { color ->
                    statusBarBackgroundColor.value = color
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
                            .background(statusBarBackgroundColor.value)
                    )
                    Box(Modifier.safeDrawingPadding()) {
                        when (currentPage.value) {
                            DemoPage.HOME -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    DemoNavigationButton(
                                        text = "Page 1",
                                        onClick = {
                                            currentPage.value = DemoPage.FIRST
                                        }
                                    )
                                    Box(Modifier.padding(top = 16.dp))
                                    DemoNavigationButton(
                                        text = "Page 2",
                                        onClick = {
                                            currentPage.value = DemoPage.SECOND
                                        }
                                    )
                                }
                            }

                            DemoPage.FIRST -> {
                                FirstPage()
                            }

                            DemoPage.SECOND -> {
                                SecondPage()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoNavigationButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                color = Color(0xFF333333),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = text,
            style = androidx.compose.ui.text.TextStyle(
                color = Color.White
            )
        )
    }
}

@Composable
private fun FirstPage() {
    ConfigureSystemBars()
}

@Composable
private fun SecondPage() {
    ConfigureSystemBars()
}
