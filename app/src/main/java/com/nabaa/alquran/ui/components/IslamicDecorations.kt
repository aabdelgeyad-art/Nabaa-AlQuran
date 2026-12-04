package com.nabaa.alquran.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

@Composable
fun IslamicStarDecoration(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFD4AF37).copy(alpha = 0.25f)
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2.2f
        drawCircle(color = color, radius = radius, center = center, style = Stroke(width = 2f))
        drawCircle(color = color, radius = radius * 0.85f, center = center, style = Stroke(width = 1.5f))
        val squareSize = radius * 1.2f
        val topLeft = Offset(center.x - squareSize / 2f, center.y - squareSize / 2f)
        drawRect(color = color, topLeft = topLeft, size = Size(squareSize, squareSize), style = Stroke(width = 2f))
        rotate(degrees = 45f, pivot = center) {
            drawRect(color = color, topLeft = topLeft, size = Size(squareSize, squareSize), style = Stroke(width = 2f))
        }
    }
}
