package com.sandvik.mysandvik.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme

@Composable
fun AccountCard(
    name: String,
    customerCode: String,
    location: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SandvikTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .fillMaxWidth()
            .background(colors.white, shape)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.blue else colors.border, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).background(if (selected) colors.blueTint else colors.background, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            SandvikIconImage(SandvikIcon.Building, if (selected) colors.blue else colors.textSecondary, size = 22.dp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(name, style = SandvikTheme.typography.bodyStrong.copy(color = colors.black))
            BasicText(customerCode, style = SandvikTheme.typography.footnote.copy(color = colors.textSecondary))
            BasicText(location, style = SandvikTheme.typography.footnote.copy(color = colors.textTertiary))
        }
        Box(
            Modifier
                .size(24.dp)
                .background(if (selected) colors.blue else colors.white, CircleShape)
                .let { if (selected) it else it.border(2.dp, colors.border, CircleShape) },
            contentAlignment = Alignment.Center,
        ) {
            if (selected) SandvikIconImage(SandvikIcon.Check, colors.white, size = 14.dp)
        }
    }
}
