package com.sandvik.mysandvik.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme

/** Placeholder wordmark, as in the Figma "Brand/Logo" component; swap for the official asset. */
@Composable
fun SandvikLogo(color: Color, height: Dp, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(height * 0.25f), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(height)) {
            val stroke = size.width * 0.14f
            listOf(0.28f, 0.5f, 0.72f).forEach { t ->
                val x = size.width * t
                drawLine(
                    color = color,
                    start = Offset(x + size.width * 0.18f, size.height * 0.1f),
                    end = Offset(x - size.width * 0.18f, size.height * 0.9f),
                    strokeWidth = stroke,
                )
            }
            drawCircle(color = color, radius = size.width / 2, style = Stroke(width = stroke * 0.6f))
        }
        BasicText(
            text = "SANDVIK",
            style = SandvikTheme.typography.title.copy(
                color = color,
                fontSize = (height.value * 0.95f).sp,
                lineHeight = height.value.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.sp,
            ),
        )
    }
}
