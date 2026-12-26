package com.teddy.ui.design.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.teddy.ui.design.screens.pages.FirstStatusBarPage
import com.teddy.ui.design.screens.pages.SecondStatusBarPage

private enum class DemoPage {
    HOME,
    FIRST,
    SECOND
}

@Composable
fun StatusBarDemoNavigation() {
    val currentPage = remember {
        mutableStateOf(DemoPage.HOME)
    }
    val transitionStartNs = remember {
        mutableStateOf(0L)
    }

    BackHandler(enabled = currentPage.value != DemoPage.HOME) {
        currentPage.value = DemoPage.HOME
    }

    when (currentPage.value) {
        DemoPage.HOME -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    space = 16.dp,
                    alignment = Alignment.CenterVertically
                )
            ) {
                FirstStatusBarPage(
                    isOpen = false,
                    onOpen = { startTimeNs ->
                        transitionStartNs.value = startTimeNs
                        currentPage.value = DemoPage.FIRST
                    }
                )
                SecondStatusBarPage(
                    isOpen = false,
                    onOpen = { startTimeNs ->
                        transitionStartNs.value = startTimeNs
                        currentPage.value = DemoPage.SECOND
                    }
                )
            }
        }

        DemoPage.FIRST -> FirstStatusBarPage(
            isOpen = true,
            startTimeNs = transitionStartNs.value
        )

        DemoPage.SECOND -> SecondStatusBarPage(
            isOpen = true,
            startTimeNs = transitionStartNs.value
        )
    }
}
