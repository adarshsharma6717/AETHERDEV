package com.sandvik.mysandvik.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.SandvikSearchField
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text

/** The bottom sheets opened from Home. Draw it over the whole screen so the backdrop covers the tab bar. */
@Composable
fun HomeSheets(state: HomeState, onEvent: (HomeEvent) -> Unit) {
    when (state.sheet) {
        HomeSheet.None -> Unit
        HomeSheet.Language -> BottomSheet(
            title = state.language.text(Str.LanguageTitle),
            onDismiss = { onEvent(HomeEvent.DismissSheet) },
        ) { LanguageList(state.language) { onEvent(HomeEvent.LanguageSelected(it)) } }
        HomeSheet.Account -> BottomSheet(
            title = state.language.text(Str.SwitchAccount),
            onDismiss = { onEvent(HomeEvent.DismissSheet) },
        ) { AccountList(state, onEvent) }
    }
}

@Composable
private fun BottomSheet(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val colors = SandvikTheme.colors
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0x66000000))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = 810.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(colors.white)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .verticalScroll(rememberScrollState())
                .padding(bottom = 40.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(width = 36.dp, height = 5.dp).background(colors.border, RoundedCornerShape(3.dp)))
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        title,
                        style = SandvikTheme.typography.heading.copy(color = colors.black),
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier.clip(CircleShape).background(colors.background).clickable(onClick = onDismiss).padding(6.dp),
                    ) { SandvikIconImage(SandvikIcon.X, colors.black, size = 18.dp) }
                }
            }
            content()
        }
    }
}

@Composable
private fun LanguageList(selected: Language, onSelect: (Language) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Language.entries.forEachIndexed { index, language ->
            if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
            Row(
                Modifier.fillMaxWidth().clickable { onSelect(language) }.padding(horizontal = 4.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    BasicText(language.nativeName, style = type.bodyStrong.copy(color = colors.black))
                    BasicText(language.englishName, style = type.footnote.copy(color = colors.textSecondary))
                }
                Box(Modifier.size(22.dp)) {
                    if (language == selected) SandvikIconImage(SandvikIcon.Check, colors.blue, size = 22.dp)
                }
            }
        }
    }
    BasicText(
        selected.text(Str.LanguageNote),
        style = type.footnote.copy(color = colors.textTertiary),
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp),
    )
}

@Composable
private fun AccountList(state: HomeState, onEvent: (HomeEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SandvikSearchField(
            value = state.accountQuery,
            onValueChange = { onEvent(HomeEvent.AccountQueryChanged(it)) },
            placeholder = state.language.text(Str.SearchAccounts),
            containerColor = colors.background,
        )
        state.visibleAccounts.forEach { account ->
            val isCurrent = account.id == state.account?.id
            val shape = RoundedCornerShape(14.dp)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(if (isCurrent) colors.blueTint else colors.white)
                    .then(if (isCurrent) Modifier else Modifier.border(BorderStroke(1.dp, colors.border), shape))
                    .clickable { onEvent(HomeEvent.AccountSelected(account.id)) }
                    .padding(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(40.dp).background(if (isCurrent) colors.blue else colors.background, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) { SandvikIconImage(SandvikIcon.Building, if (isCurrent) colors.white else colors.textSecondary, size = 20.dp) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BasicText(account.name, style = type.bodyStrong.copy(color = colors.black))
                    val detail = if (isCurrent) "${account.customerCode} · ${state.language.text(Str.Current)}" else account.customerCode
                    BasicText(detail, style = type.footnote.copy(color = colors.textSecondary))
                }
                if (isCurrent) SandvikIconImage(SandvikIcon.Check, colors.blue, size = 22.dp)
            }
        }
    }
}
