package com.sandvik.mysandvik.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme

@Composable
fun AddToCartButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = SandvikTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.blue)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(SandvikIcon.Cart, colors.white, size = 20.dp)
        BasicText(label, style = SandvikTheme.typography.bodyStrong.copy(color = colors.white))
    }
}
