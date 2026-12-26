package com.teddy.ui.design.system

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

internal val LocalStatusBarColorSetter = staticCompositionLocalOf<(Color) -> Unit> {
    { _ -> }
}

/**
 * Call this from the currently visible screen to choose its Status Bar background.
 * The actual Status Bar area is drawn by the screen host.
 */
@Composable
fun SetStatusBarBackgroundColor(color: Color) {
    val setStatusBarColor = LocalStatusBarColorSetter.current

    SideEffect {
        setStatusBarColor(color)
    }
}

enum class StatusBarIconMode {
    FOLLOW_SYSTEM,
    LIGHT_ICONS,
    DARK_ICONS
}

/**
 * Configure the Status Bar from a screen.
 *
 * FOLLOW_SYSTEM: black icons in light theme, white icons in dark theme.
 * LIGHT_ICONS: white icons.
 * DARK_ICONS: black icons.
 */
@Composable
fun ConfigureSystemBars(
    statusBarColor: Color? = null,
    statusBarIcons: StatusBarIconMode = StatusBarIconMode.FOLLOW_SYSTEM,
    statusBarVisible: Boolean = true
) {
    val context = LocalContext.current
    val window = context.findActivity()?.window

    if (statusBarColor != null) {
        SetStatusBarBackgroundColor(statusBarColor)
    }

    if (window != null) {
        val isDarkTheme =
            (context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES

        DisposableEffect(window) {
            val originalFlags = window.decorView.systemUiVisibility

            onDispose {
                window.decorView.systemUiVisibility = originalFlags
            }
        }

        SideEffect {
            val decorView = window.decorView
            var flags = decorView.systemUiVisibility

            flags = when (statusBarIcons) {
                StatusBarIconMode.FOLLOW_SYSTEM -> {
                    if (isDarkTheme) {
                        flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                    } else {
                        flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    }
                }

                StatusBarIconMode.LIGHT_ICONS ->
                    flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()

                StatusBarIconMode.DARK_ICONS ->
                    flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }

            flags = if (statusBarVisible) {
                flags and View.SYSTEM_UI_FLAG_FULLSCREEN.inv()
            } else {
                flags or View.SYSTEM_UI_FLAG_FULLSCREEN
            }

            decorView.systemUiVisibility = flags
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
