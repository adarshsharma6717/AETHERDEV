package com.sandvik.mysandvik.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.SandvikSegmentedControl
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.notifications.Notification
import com.sandvik.mysandvik.domain.notifications.NotificationKind
import com.sandvik.mysandvik.presentation.fleet.CenteredHeader
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text
import com.sandvik.mysandvik.presentation.i18n.timeAgo
import org.koin.compose.viewmodel.koinViewModel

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
        CenteredHeader(language.text(Str.NotificationsTitle), onBack)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            SandvikSegmentedControl(
                options = listOf(language.text(Str.FilterAll), language.text(Str.FilterUnread, state.unreadCount.toString())),
                selectedIndex = state.filter.ordinal,
                onSelect = { onEvent(NotificationsEvent.SetFilter(NotificationFilter.entries[it])) },
                modifier = Modifier.width(152.dp),
            )
            Box(Modifier.weight(1f))
            val canMarkAll = state.unreadCount > 0
            Row(
                Modifier.clickable(enabled = canMarkAll) { onEvent(NotificationsEvent.MarkAllRead) },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val tint = if (canMarkAll) colors.blue else colors.blue.copy(alpha = 0.35f)
                SandvikIconImage(SandvikIcon.Check, tint, size = 16.dp)
                BasicText(language.text(Str.MarkAllRead), style = type.footnote.copy(color = tint))
            }
        }
        if (state.sections.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                BasicText(language.text(Str.AllCaughtUp), style = type.body.copy(color = colors.textSecondary))
            }
        } else {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.sections.forEach { section ->
                    BasicText(
                        language.text(section.day.label()).uppercase(),
                        style = type.footnote.copy(color = colors.textSecondary),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white)) {
                        section.items.forEachIndexed { index, item ->
                            if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
                            NotificationRow(item, language, onClick = { onEvent(NotificationsEvent.MarkRead(item.id)) })
                        }
                    }
                }
                BasicText(
                    language.text(Str.EmailNotificationsHint),
                    style = type.footnote.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                )
            }
        }
    }
}

private fun NotificationDay.label() = when (this) {
    NotificationDay.Today -> Str.DayToday
    NotificationDay.Yesterday -> Str.DayYesterday
    NotificationDay.Earlier -> Str.DayEarlier
}

private class KindStyle(val icon: SandvikIcon, val tint: Color, val background: Color)

@Composable
private fun NotificationKind.style(): KindStyle {
    val colors = SandvikTheme.colors
    return when (this) {
        NotificationKind.OrderShipped -> KindStyle(SandvikIcon.Package, colors.blue, colors.blueTint)
        NotificationKind.Quotation -> KindStyle(SandvikIcon.Tag, colors.green, colors.greenTint)
        NotificationKind.Maintenance -> KindStyle(SandvikIcon.Clock, colors.sand, colors.sandTint)
        NotificationKind.Bulletin -> KindStyle(SandvikIcon.File, colors.black, colors.background)
        NotificationKind.Delivered -> KindStyle(SandvikIcon.Check, colors.green, colors.greenTint)
        NotificationKind.General -> KindStyle(SandvikIcon.Bell, colors.black, colors.background)
    }
}

@Composable
private fun NotificationRow(item: Notification, language: Language, onClick: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val style = item.kind.style()
    Row(
        Modifier.fillMaxWidth().clickable(enabled = !item.isRead, onClick = onClick).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(style.background), contentAlignment = Alignment.Center) {
            SandvikIconImage(style.icon, style.tint, size = 20.dp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    item.title,
                    style = (if (item.isRead) type.body else type.bodyStrong).copy(color = colors.black),
                    modifier = Modifier.weight(1f),
                )
                BasicText(item.timeLabel.ifEmpty { language.timeAgo(item.ageMinutes) }, style = type.footnote.copy(color = colors.textSecondary))
                Box(Modifier.padding(start = 8.dp).size(6.dp).background(if (item.isRead) Color.Transparent else colors.blue, CircleShape))
            }
            BasicText(item.message, style = type.footnote.copy(color = colors.textSecondary))
        }
    }
}
