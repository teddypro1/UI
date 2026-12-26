package com.teddy.ui.design.screens.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.teddy.ui.design.system.ConfigureSystemBars

@Composable
fun FirstStatusBarPage(
    isOpen: Boolean,
    onOpen: () -> Unit = {}
) {
    if (isOpen) {
        ConfigureSystemBars()
    } else {
        Box(
            modifier = Modifier
                .background(Color(0xFF333333), RoundedCornerShape(8.dp))
                .clickable(onClick = onOpen)
                .padding(horizontal = 32.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                text = "Page 1",
                style = androidx.compose.ui.text.TextStyle(color = Color.White)
            )
        }
        Box(Modifier.padding(top = 16.dp))
    }
}
