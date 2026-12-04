package com.filo.filemanager.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.filo.filemanager.ui.expressive.LocalExpressiveColors

@Composable
fun Modifier.appGradientBackground(): Modifier {
    val exprColors = LocalExpressiveColors.current
    val isAmoled = exprColors.isAmoled
    val fallback = if (isAmoled) Color(0xFF000000) else Color(0xFF1B1210)
    val bg = if (exprColors.bg != Color.Unspecified) exprColors.bg else fallback
    val textColor = if (exprColors.text != Color.Unspecified) exprColors.text else Color(0xFFFFE4DC)
    val baseGlow = if (exprColors.glow != Color.Unspecified) exprColors.glow else Color(0xFF7A4A3F)
    val glowColor = if (isAmoled) baseGlow.copy(alpha = baseGlow.alpha * 0.50f) else baseGlow
    val radiusScale = if (isAmoled) 0.82f else 1.0f
    val lineStrokeColor = if (exprColors.line != Color.Unspecified) {
        exprColors.line.copy(alpha = exprColors.lineAlpha)
    } else {
        textColor.copy(alpha = 0.14f)
    }
    return this.drawWithCache {
        val trCenter = Offset(size.width * 0.90f, 0f)
        val trRadius = size.height * 0.46f * radiusScale
        val trBrush = Brush.radialGradient(
            colors = listOf(glowColor, Color.Transparent),
            center = trCenter,
            radius = trRadius
        )

        val tlCenter = Offset(size.width * 0.10f, 0f)
        val tlRadius = size.height * 0.30f * radiusScale
        val tlBrush = Brush.radialGradient(
            colors = listOf(glowColor.copy(alpha = glowColor.alpha * 0.35f), Color.Transparent),
            center = tlCenter,
            radius = tlRadius
        )

        val brCenter = Offset(size.width * 1.05f, size.height * 0.95f)
        val maxRadius = size.width * 0.90f
        val ringCount = 5
        val stroke = Stroke(width = 1.4f.dp.toPx())
        val ringsPath = Path().apply {
            for (i in 1..ringCount) {
                val r = maxRadius * (i.toFloat() / ringCount)
                addOval(Rect(center = brCenter, radius = r))
            }
        }

        onDrawBehind {
            drawRect(color = bg)
            drawCircle(brush = trBrush, radius = trRadius, center = trCenter)
            drawCircle(brush = tlBrush, radius = tlRadius, center = tlCenter)
            drawPath(path = ringsPath, color = lineStrokeColor, style = stroke)
        }
    }
}
