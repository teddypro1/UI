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
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class CircleDesignSettings(
    val shapeWidth: Int = 180,
    val shapeHeight: Int = 180,
    val sides: Int = 6,
    val cornerRadius: Int = 0,
    val rotation: Int = 0,
    val starDepth: Int = 50,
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
fun AdvancedShapePreview(
    settings: CircleDesignSettings,
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(settings.shapeWidth.dp, settings.shapeHeight.dp)
            .drawBehind {
                val isStar = settings.starDepth < 100
                val pointCount = if (isStar) settings.sides * 2 else settings.sides
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val outerRadiusX = size.width / 2f
                val outerRadiusY = size.height / 2f
                val rotationRadians = (settings.rotation - 90) * PI.toFloat() / 180f
                val points = (0 until pointCount).map { index ->
                    val isOuter = !isStar || index % 2 == 0
                    val depth = if (isOuter) 1f else settings.starDepth / 100f
                    val angle = rotationRadians + index * 2f * PI.toFloat() / pointCount
                    Offset(
                        centerX + cos(angle) * outerRadiusX * depth,
                        centerY + sin(angle) * outerRadiusY * depth
                    )
                }
                val cutDistance = settings.cornerRadius.dp.toPx()
                val starts = points.indices.map { index ->
                    val current = points[index]
                    val previous = points[(index - 1 + points.size) % points.size]
                    val dx = previous.x - current.x
                    val dy = previous.y - current.y
                    val length = kotlin.math.sqrt(dx * dx + dy * dy)
                    val cut = min(cutDistance, length * 0.45f)
                    Offset(current.x + dx / length * cut, current.y + dy / length * cut)
                }
                val ends = points.indices.map { index ->
                    val current = points[index]
                    val next = points[(index + 1) % points.size]
                    val dx = next.x - current.x
                    val dy = next.y - current.y
                    val length = kotlin.math.sqrt(dx * dx + dy * dy)
                    val cut = min(cutDistance, length * 0.45f)
                    Offset(current.x + dx / length * cut, current.y + dy / length * cut)
                }
                val path = Path().apply {
                    moveTo(starts[0].x, starts[0].y)
                    for (index in points.indices) {
                        quadraticTo(points[index].x, points[index].y, ends[index].x, ends[index].y)
                        val nextStart = starts[(index + 1) % points.size]
                        lineTo(nextStart.x, nextStart.y)
                    }
                    close()
                }
                drawPath(path, Color(settings.backgroundColor))
                if (settings.borderWidth > 0) {
                    drawPath(
                        path,
                        Color(settings.borderColor),
                        style = Stroke(width = settings.borderWidth.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                color = Color(settings.textColor),
                fontSize = settings.fontSize.sp
            )
        )
    }
}

@Composable
fun CircleDesignController(
    settings: CircleDesignSettings,
    onSettingsChange: (CircleDesignSettings) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xF0202020), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF555555), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SliderSetting("Width", settings.shapeWidth, 100, 280) {
            onSettingsChange(settings.copy(shapeWidth = it))
        }
        SliderSetting("Height", settings.shapeHeight, 100, 280) {
            onSettingsChange(settings.copy(shapeHeight = it))
        }
        SliderSetting("Sides", settings.sides, 3, 12) {
            onSettingsChange(settings.copy(sides = it))
        }
        SliderSetting("Corner radius", settings.cornerRadius, 0, 60) {
            onSettingsChange(settings.copy(cornerRadius = it))
        }
        SliderSetting("Rotation", settings.rotation, 0, 360) {
            onSettingsChange(settings.copy(rotation = it))
        }
        SliderSetting("Star depth (100 = polygon)", settings.starDepth, 10, 100) {
            onSettingsChange(settings.copy(starDepth = it))
        }
        SettingColorRow("Fill", settings.backgroundColor) {
            onSettingsChange(settings.copy(backgroundColor = it))
        }
        SettingColorRow("Border", settings.borderColor) {
            onSettingsChange(settings.copy(borderColor = it))
        }
        SliderSetting("Border width", settings.borderWidth, 0, 12) {
            onSettingsChange(settings.copy(borderWidth = it))
        }
        SettingColorRow("Text", settings.textColor) {
            onSettingsChange(settings.copy(textColor = it))
        }
        SliderSetting("Font size", settings.fontSize, 10, 48) {
            onSettingsChange(settings.copy(fontSize = it))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmallControllerButton("Save", Modifier.weight(1f), onSave)
            SmallControllerButton("Reset", Modifier.weight(1f), onReset)
        }
    }
}

@Composable
private fun SliderSetting(
    label: String,
    value: Int,
    minimum: Int,
    maximum: Int,
    onValueChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(label, style = TextStyle(color = Color.White, fontSize = 11.sp))
            BasicText("$value", style = TextStyle(color = Color.White, fontSize = 10.sp))
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = minimum.toFloat()..maximum.toFloat()
        )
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
