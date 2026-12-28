package com.sandvik.mysandvik.presentation.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text

/** What the shell knows about connectivity, so any screen can show its offline variant. */
data class Connectivity(
    val isOnline: Boolean = true,
    val language: Language = Language.English,
    val sentPendingOrders: Int = 0,
    val onViewSent: () -> Unit = {},
    val onDismissSent: () -> Unit = {},
)

val LocalConnectivity = compositionLocalOf { Connectivity() }

/** The prototype shows the data as synced at this fixed time. */
const val LastSyncedAt = "09:12"

@Composable
fun OfflineNotice(modifier: Modifier = Modifier, horizontalPadding: Dp = 16.dp) {
    val connectivity = LocalConnectivity.current
    if (connectivity.isOnline) return
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = connectivity.language
    Row(
        modifier.fillMaxWidth().padding(horizontal = horizontalPadding).clip(RoundedCornerShape(16.dp)).background(colors.white).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(SandvikIcon.WifiOff, colors.black, size = 22.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(language.text(Str.OfflineTitle), style = type.bodyStrong.copy(color = colors.black))
            BasicText(language.text(Str.OfflineNotice, LastSyncedAt), style = type.footnote.copy(color = colors.textSecondary))
        }
        BasicText(language.text(Str.OfflineRetry), style = type.footnoteStrong.copy(color = colors.blue))
    }
}

@Composable
fun BackOnlineNotice(modifier: Modifier = Modifier) {
    val connectivity = LocalConnectivity.current
    if (!connectivity.isOnline || connectivity.sentPendingOrders == 0) return
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = connectivity.language
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(16.dp)).background(colors.greenTint).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(SandvikIcon.Check, colors.green, size = 22.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(language.text(Str.BackOnlineTitle), style = type.bodyStrong.copy(color = colors.black))
            BasicText(
                language.text(Str.BackOnlineSent, connectivity.sentPendingOrders.toString()),
                style = type.footnote.copy(color = colors.textSecondary),
            )
        }
        BasicText(
            language.text(Str.BackOnlineView),
            style = type.footnoteStrong.copy(color = colors.blue),
            modifier = Modifier.clickable {
                connectivity.onDismissSent()
                connectivity.onViewSent()
            },
        )
    }
}
