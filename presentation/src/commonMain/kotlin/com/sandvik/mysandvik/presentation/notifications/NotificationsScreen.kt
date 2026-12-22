package com.sandvik.mysandvik.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.notifications.Notification
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text
import com.sandvik.mysandvik.presentation.i18n.timeAgo
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun NotificationsScreen(onBack: () -> Unit, viewModel: NotificationsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    NotificationsContent(state, viewModel::onEvent, onBack)
}

@Composable
fun NotificationsContent(state: NotificationsState, onEvent: (NotificationsEvent) -> Unit, onBack: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    Column(Modifier.fillMaxSize().background(colors.background).pointerInput(Unit) {}) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(colors.white).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { SandvikIconImage(SandvikIcon.ChevronLeft, colors.black, size = 22.dp) }
            BasicText(
                language.text(Str.NotificationsTitle),
                style = type.title.copy(color = colors.black),
                modifier = Modifier.weight(1f),
            )
            if (state.unreadCount > 0) {
                BasicText(
                    language.text(Str.MarkAllRead),
                    style = type.footnoteStrong.copy(color = colors.blue),
                    modifier = Modifier.clickable { onEvent(NotificationsEvent.MarkAllRead) },
                )
            }
        }
        if (state.notifications.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                BasicText(language.text(Str.AllCaughtUp), style = type.body.copy(color = colors.textSecondary))
            }
        } else {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.notifications.forEach { item ->
                    NotificationRow(item, state, onClick = { onEvent(NotificationsEvent.MarkRead(item.id)) })
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(item: Notification, state: NotificationsState, onClick: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (item.isRead) colors.white else colors.blueTint)
            .clickable(enabled = !item.isRead, onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.padding(top = 6.dp).size(8.dp).background(if (item.isRead) colors.white else colors.blue, CircleShape),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BasicText(
                item.title,
                style = (if (item.isRead) type.body else type.bodyStrong).copy(color = colors.black),
            )
            BasicText(item.message, style = type.footnote.copy(color = colors.textSecondary))
            BasicText(state.language.timeAgo(item.ageMinutes), style = type.caption.copy(color = colors.textTertiary))
        }
    }
}
