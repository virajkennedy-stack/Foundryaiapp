package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FoundryOrangeGradientEnd
import com.example.ui.theme.FoundryOrangePrimary
import com.example.ui.theme.FoundryPurpleSecondary

@Composable
fun FoundrySymbol(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    color: Color? = null
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val purpleColor = FoundryPurpleSecondary

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val radiusX = w * 0.46f
        val radiusY = h * 0.46f
        val innerFactor = 0.16f

        // Star 4-point curved path
        val starPath = Path().apply {
            moveTo(cx, cy - radiusY)
            quadraticTo(
                cx + radiusX * innerFactor, cy - radiusY * innerFactor,
                cx + radiusX, cy
            )
            quadraticTo(
                cx + radiusX * innerFactor, cy + radiusY * innerFactor,
                cx, cy + radiusY
            )
            quadraticTo(
                cx - radiusX * innerFactor, cy + radiusY * innerFactor,
                cx - radiusX, cy
            )
            quadraticTo(
                cx - radiusX * innerFactor, cy - radiusY * innerFactor,
                cx, cy - radiusY
            )
            close()
        }

        if (color != null) {
            drawPath(path = starPath, color = color)
        } else {
            // Draw subtle outer glow/ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.5f
                ),
                radius = w * 0.5f
            )

            // Draw filled star with vibrant gradient
            drawPath(
                path = starPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        FoundryOrangePrimary,
                        FoundryOrangeGradientEnd,
                        purpleColor
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            // Inner highlight stroke for depth
            drawPath(
                path = starPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.5f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}

