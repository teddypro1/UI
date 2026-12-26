package com.teddy.ui.design.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

    BackHandler(enabled = currentPage.value != DemoPage.HOME) {
        currentPage.value = DemoPage.HOME
    }

    when (currentPage.value) {
        DemoPage.HOME -> StatusBarDemoButtons(
            onFirstPageClick = {
                currentPage.value = DemoPage.FIRST
            },
            onSecondPageClick = {
                currentPage.value = DemoPage.SECOND
            }
        )

        DemoPage.FIRST -> FirstStatusBarPage()
        DemoPage.SECOND -> SecondStatusBarPage()
    }
}
