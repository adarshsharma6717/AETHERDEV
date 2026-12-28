package com.sandvik.mysandvik.presentation.more

import com.sandvik.mysandvik.designsystem.components.SandvikButton
import com.sandvik.mysandvik.designsystem.components.PillStatus
import com.sandvik.mysandvik.designsystem.components.StatusPill
import com.sandvik.mysandvik.presentation.shell.OfflineNotice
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.SandvikToggle
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.fleet.CenteredHeader
import com.sandvik.mysandvik.presentation.i18n.text
import com.sandvik.mysandvik.presentation.shop.formatMoney
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MoreScreen(
    onOpenLanguage: () -> Unit,
    onSwitchAccount: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit,
    viewModel: MoreViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    MoreContent(
        state,
        viewModel::onEvent,
        onOpenLanguage,
        onSwitchAccount,
        onOpenNotifications,
        onSignOut = {
            viewModel.onEvent(MoreEvent.Back)
            onSignOut()
        },
    )
}

@Composable
fun MoreContent(
    state: MoreState,
    onEvent: (MoreEvent) -> Unit,
    onOpenLanguage: () -> Unit,
    onSwitchAccount: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit,
) {
    val language = state.language
    Column(Modifier.fillMaxSize().background(SandvikTheme.colors.background)) {
        when (state.step) {
            MoreStep.Menu -> {
                Menu(state, onEvent, onOpenLanguage, onSwitchAccount, onOpenNotifications, onSignOut)
            }
            MoreStep.MyAccount -> {
                CenteredHeader(language.text(Str.MyAccount)) { onEvent(MoreEvent.Back) }
                MyAccount(state, onEvent, onOpenLanguage)
            }
            MoreStep.PendingOrders -> {
                CenteredHeader(language.text(Str.PendingOrdersTitle)) { onEvent(MoreEvent.Back) }
                PendingOrders(state, onEvent)
            }
        }
    }
}

private fun initials(name: String) = name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

@Composable
private fun Avatar(name: String, size: androidx.compose.ui.unit.Dp) {
    val colors = SandvikTheme.colors
    Box(Modifier.size(size).clip(CircleShape).background(colors.sand), contentAlignment = Alignment.Center) {
        BasicText(initials(name), style = SandvikTheme.typography.bodyStrong.copy(color = colors.black))
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SandvikTheme.colors.white)) { content() }
}

@Composable
private fun Divider() {
    Box(Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(SandvikTheme.colors.border))
}

@Composable
private fun Menu(
    state: MoreState,
    onEvent: (MoreEvent) -> Unit,
    onOpenLanguage: () -> Unit,
    onSwitchAccount: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit,
) {
    val language = state.language
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val name = state.user?.name.orEmpty()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 58.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BasicText(language.text(Str.TabMore), style = type.heading.copy(color = colors.black), modifier = Modifier.padding(bottom = 4.dp))
        if (!state.isOnline) {
            OfflineNotice(horizontalPadding = 0.dp)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                BasicText("Signed in · works offline until 10 Dec 2026", style = type.bodyStrong.copy(color = colors.black))
                BasicText("Your session stays valid without a connection. Connect before it expires to stay signed in.", style = type.footnote.copy(color = colors.textSecondary))
            }
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white)
                .clickable { onEvent(MoreEvent.OpenMyAccount) }.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(name, 52.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(name, style = type.bodyStrong.copy(color = colors.black))
                BasicText(state.user?.email.orEmpty(), style = type.footnote.copy(color = colors.textSecondary))
                BasicText(language.text(Str.MyAccount), style = type.footnoteStrong.copy(color = colors.blue))
            }
            SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
        }
        Card {
            MenuRow(SandvikIcon.Switch, language.text(Str.SwitchAccount), detail = if (state.isOnline) state.account?.name.orEmpty().substringBeforeLast(" Gold Mine").substringBeforeLast(" Operations") else language.text(Str.OnlineOnly), onClick = onSwitchAccount)
            Divider()
            MenuRow(SandvikIcon.Globe, language.text(Str.LanguageTitle), detail = state.language.nativeName, onClick = onOpenLanguage)
            Divider()
            MenuRow(
                SandvikIcon.Bell,
                language.text(Str.NotificationsTitle),
                detail = state.unreadNotifications.takeIf { it > 0 }?.let { language.text(Str.NewCount, it.toString()) },
                onClick = onOpenNotifications,
            )
        }
        Card {
            MenuRow(SandvikIcon.Package, language.text(Str.Orders), detail = state.pendingOrders.size.takeIf { it > 0 }?.toString(), onClick = { onEvent(MoreEvent.OpenPendingOrders) })
            Divider()
            MenuRow(SandvikIcon.File, language.text(Str.Quotations), onClick = {})
            Divider()
            MenuRow(SandvikIcon.Tag, language.text(Str.Templates), onClick = {})
        }
        Card {
            MenuRow(SandvikIcon.Help, language.text(Str.HelpFaq), onClick = {})
            Divider()
            MenuRow(SandvikIcon.Mail, language.text(Str.ContactSupport), onClick = {})
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable(onClick = onSignOut).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SandvikIconImage(SandvikIcon.Logout, colors.red, size = 22.dp)
            Column {
                BasicText(language.text(Str.SignOutAction), style = type.bodyStrong.copy(color = colors.red))
                if (!state.isOnline) BasicText("Unavailable offline — signing in again needs a connection", style = type.footnote.copy(color = colors.textSecondary))
            }
        }
        BasicText(
            language.text(Str.AppVersion, "1.0"),
            style = type.footnote.copy(color = colors.textTertiary, textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        )
    }
}

@Composable
private fun MenuRow(icon: SandvikIcon, label: String, detail: String? = null, onClick: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(icon, colors.black, size = 22.dp)
        BasicText(label, style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.weight(1f))
        if (detail != null) BasicText(detail, style = type.footnote.copy(color = colors.textSecondary))
        SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
    }
}

@Composable
private fun MyAccount(state: MoreState, onEvent: (MoreEvent) -> Unit, onOpenLanguage: () -> Unit) {
    val language = state.language
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val user = state.user
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Avatar(user?.name.orEmpty(), 72.dp)
            BasicText(user?.name.orEmpty(), style = type.title.copy(color = colors.black), modifier = Modifier.padding(top = 8.dp))
            BasicText(
                listOf(user?.jobTitle.orEmpty(), state.account?.name.orEmpty()).filter { it.isNotBlank() }.joinToString(" · "),
                style = type.footnote.copy(color = colors.textSecondary),
            )
            BasicText(language.text(Str.EditProfile), style = type.footnoteStrong.copy(color = colors.blue))
        }
        SectionTitle(language.text(Str.PersonalInformation))
        Card {
            InfoRow(language.text(Str.NameLabel), user?.name.orEmpty())
            Divider()
            InfoRow(language.text(Str.EmailLabel), user?.email.orEmpty())
            Divider()
            InfoRow(language.text(Str.PhoneLabel), user?.phone.orEmpty())
            Divider()
            InfoRow(language.text(Str.CompanyLabel), state.account?.name.orEmpty())
            Divider()
            InfoRow(language.text(Str.CustomerNoLabel), state.account?.customerCode.orEmpty())
        }
        SectionTitle(language.text(Str.SettingsTitle))
        Card {
            Row(Modifier.fillMaxWidth().clickable(onClick = onOpenLanguage).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText(language.text(Str.LanguageTitle), style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.weight(1f))
                BasicText(language.nativeName, style = type.footnote.copy(color = colors.textSecondary))
                SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
            }
            Divider()
            ToggleRow(language.text(Str.FaceIdSignIn), state.faceIdEnabled) { onEvent(MoreEvent.SetFaceId(it)) }
            Divider()
            ToggleRow(language.text(Str.PushNotifications), state.pushEnabled) { onEvent(MoreEvent.SetPush(it)) }
            Divider()
            ToggleRow(language.text(Str.OfflineMode), !state.isOnline) { onEvent(MoreEvent.SetOnline(!it)) }
            Divider()
            InfoRow(language.text(Str.OfflineData), language.text(Str.OfflineDataSynced))
        }
        SectionTitle(language.text(Str.PrivacyTitle))
        Card {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText(language.text(Str.TermsPrivacy), style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.weight(1f))
                SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
            }
            Divider()
            BasicText(language.text(Str.DeleteAccount), style = type.bodyStrong.copy(color = colors.red), modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    BasicText(
        text.uppercase(),
        style = SandvikTheme.typography.footnoteStrong.copy(color = SandvikTheme.colors.textSecondary),
        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicText(label, style = type.body.copy(color = colors.black), modifier = Modifier.weight(1f))
        BasicText(value, style = type.footnote.copy(color = colors.textSecondary, textAlign = TextAlign.End))
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicText(label, style = SandvikTheme.typography.bodyStrong.copy(color = SandvikTheme.colors.black), modifier = Modifier.weight(1f))
        SandvikToggle(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun PendingOrders(state: MoreState, onEvent: (MoreEvent) -> Unit) {
    val language = state.language
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.pendingOrders.isEmpty()) {
            BasicText(language.text(Str.NoPendingOrders), style = type.body.copy(color = colors.textSecondary))
        } else {
            BasicText(
                language.text(Str.PendingWaitingSection, state.pendingOrders.size.toString()),
                style = type.footnoteStrong.copy(color = colors.textSecondary),
            )
        }
        state.pendingOrders.forEach { order ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText(order.reference, style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.weight(1f))
                    StatusPill(PillStatus.OnOrder, label = language.text(Str.Pending))
                }
                BasicText(
                    language.text(Str.PendingSavedOnDevice, order.lines.sumOf { it.quantity }.toString()),
                    style = type.footnote.copy(color = colors.textSecondary),
                )
                BasicText(
                    language.text(Str.PendingEstimate, formatMoney(order.totalMinor, order.currency)),
                    style = type.bodyStrong.copy(color = colors.black),
                )
                Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    BasicText(language.text(Str.PendingEdit), style = type.footnoteStrong.copy(color = colors.blue))
                    BasicText(
                        language.text(Str.PendingDelete),
                        style = type.footnoteStrong.copy(color = colors.red),
                        modifier = Modifier.clickable { onEvent(MoreEvent.DeletePendingOrder(order.reference)) },
                    )
                }
            }
        }
        if (state.pendingOrders.isNotEmpty()) {
            BasicText(language.text(Str.PendingExplanation), style = type.footnote.copy(color = colors.textSecondary))
            if (state.isOnline) {
                SandvikButton(language.text(Str.PendingSendNow), onClick = {})
            } else {
                Box(Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp)).background(colors.border), contentAlignment = Alignment.Center) {
                    BasicText(language.text(Str.PendingSendNow), style = type.bodyStrong.copy(color = colors.textTertiary))
                }
                BasicText(
                    language.text(Str.PendingSendNowHint),
                    style = type.footnote.copy(color = colors.textTertiary, textAlign = TextAlign.Center),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
