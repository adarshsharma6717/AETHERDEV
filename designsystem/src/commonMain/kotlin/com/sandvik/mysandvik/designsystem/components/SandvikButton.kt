package com.sandvik.mysandvik.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme

enum class ButtonStyle { Primary, Dark, Secondary, Outline, Destructive, OutlineOnDark }

@Composable
fun SandvikButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
) {
    val colors = SandvikTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val background: Color
    val content: Color
    var border: BorderStroke? = null
    when (style) {
        ButtonStyle.Primary -> { background = colors.blue; content = colors.white }
        ButtonStyle.Dark -> { background = colors.black; content = colors.white }
        ButtonStyle.Secondary -> { background = colors.background; content = colors.black }
        ButtonStyle.Outline -> {
            background = colors.white; content = colors.black
            border = BorderStroke(1.dp, colors.border)
        }
        ButtonStyle.OutlineOnDark -> {
            background = Color.Transparent; content = colors.white
            border = BorderStroke(1.dp, colors.white)
        }
        ButtonStyle.Destructive -> {
            background = colors.white; content = colors.red
            border = BorderStroke(1.dp, colors.border)
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(background)
            .let { if (border != null) it.border(border, shape) else it }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = label,
            style = SandvikTheme.typography.bodyStrong.copy(color = content),
        )
    }
}
