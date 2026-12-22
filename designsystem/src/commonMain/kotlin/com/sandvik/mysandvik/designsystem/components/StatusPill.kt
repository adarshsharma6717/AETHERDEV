package com.sandvik.mysandvik.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme

enum class PillStatus(val label: String) {
    Active("Active"),
    Inactive("Inactive"),
    OnOrder("On order"),
    InStock("In stock"),
    CheckAvailability("Check availability"),
    ServiceDue("Service due"),
}

@Composable
fun StatusPill(status: PillStatus, modifier: Modifier = Modifier, label: String = status.label) {
    val colors = SandvikTheme.colors
    val background: Color
    val foreground: Color
    val dot: Color
    when (status) {
        PillStatus.Active, PillStatus.InStock -> {
            background = colors.greenTint; foreground = colors.green; dot = colors.green
        }
        PillStatus.OnOrder, PillStatus.ServiceDue -> {
            background = colors.sandTint; foreground = colors.sand; dot = colors.sand
        }
        PillStatus.Inactive, PillStatus.CheckAvailability -> {
            background = colors.background; foreground = colors.textSecondary; dot = colors.textSecondary
        }
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .padding(start = 8.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
        BasicText(
            text = label,
            style = SandvikTheme.typography.footnoteStrong.copy(color = foreground),
        )
    }
}
