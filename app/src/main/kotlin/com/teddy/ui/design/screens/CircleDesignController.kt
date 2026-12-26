package com.teddy.ui.design.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class CircleDesignSettings(
    val circleSize: Int = 180,
    val backgroundColor: Long = 0xFF333333,
    val borderColor: Long = 0xFF777777,
    val borderWidth: Int = 2,
    val textColor: Long = 0xFFFFFFFF,
    val fontSize: Int = 24
)

private val designColors = listOf(
    0xFF333333, 0xFF000000, 0xFFFFFFFF, 0xFFEF5350,
    0xFF42A5F5, 0xFF66BB6A, 0xFFFFCA28, 0xFFAB47BC
)

@Composable
fun CircleDesignController(
    settings: CircleDesignSettings,
    onSettingsChange: (CircleDesignSettings) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xF0202020), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF555555), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        SettingNumberRow(
            label = "Circle",
            value = "${settings.circleSize} dp",
            onMinus = {
                onSettingsChange(settings.copy(circleSize = (settings.circleSize - 10).coerceAtLeast(100)))
            },
            onPlus = {
                onSettingsChange(settings.copy(circleSize = (settings.circleSize + 10).coerceAtMost(280)))
            }
        )

        SettingColorRow(
            label = "Fill",
            selected = settings.backgroundColor,
            onSelect = { onSettingsChange(settings.copy(backgroundColor = it)) }
        )

        SettingColorRow(
            label = "Border",
            selected = settings.borderColor,
            onSelect = { onSettingsChange(settings.copy(borderColor = it)) }
        )

        SettingNumberRow(
            label = "Border width",
            value = "${settings.borderWidth} dp",
            onMinus = {
                onSettingsChange(settings.copy(borderWidth = (settings.borderWidth - 1).coerceAtLeast(0)))
            },
            onPlus = {
                onSettingsChange(settings.copy(borderWidth = (settings.borderWidth + 1).coerceAtMost(12)))
            }
        )

        SettingColorRow(
            label = "Text",
            selected = settings.textColor,
            onSelect = { onSettingsChange(settings.copy(textColor = it)) }
        )

        SettingNumberRow(
            label = "Font size",
            value = "${settings.fontSize} sp",
            onMinus = {
                onSettingsChange(settings.copy(fontSize = (settings.fontSize - 1).coerceAtLeast(10)))
            },
            onPlus = {
                onSettingsChange(settings.copy(fontSize = (settings.fontSize + 1).coerceAtMost(48)))
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmallControllerButton(
                text = "Save",
                modifier = Modifier.weight(1f),
                onClick = onSave
            )
            SmallControllerButton(
                text = "Reset",
                modifier = Modifier.weight(1f),
                onClick = onReset
            )
        }
    }
}

@Composable
private fun SettingNumberRow(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BasicText(label, style = TextStyle(color = Color.White, fontSize = 11.sp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallControllerButton(text = "−", onClick = onMinus)
            BasicText(value, style = TextStyle(color = Color.White, fontSize = 10.sp))
            SmallControllerButton(text = "+", onClick = onPlus)
        }
    }
}

@Composable
private fun SettingColorRow(
    label: String,
    selected: Long,
    onSelect: (Long) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BasicText(label, style = TextStyle(color = Color.White, fontSize = 11.sp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            designColors.forEach { colorValue ->
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .background(Color(colorValue), CircleShape)
                        .then(
                            if (selected == colorValue) Modifier.border(2.dp, Color.White, CircleShape)
                            else Modifier.border(1.dp, Color(0xFF888888), CircleShape)
                        )
                        .clickable { onSelect(colorValue) }
                )
            }
        }
    }
}

@Composable
private fun SmallControllerButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(Color(0xFF454545), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(text, style = TextStyle(color = Color.White, fontSize = 11.sp))
    }
}
