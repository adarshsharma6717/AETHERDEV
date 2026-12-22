package com.sandvik.mysandvik.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme

/** A numbered callout on an IPC illustration. */
@Composable
fun IpcHotspot(number: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = SandvikTheme.colors
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (selected) colors.blue else colors.white)
            .border(2.dp, if (selected) colors.white else colors.blue, CircleShape)
            .semantics { this.selected = selected }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            number.toString(),
            style = SandvikTheme.typography.footnoteStrong.copy(color = if (selected) colors.white else colors.blue),
        )
    }
}
