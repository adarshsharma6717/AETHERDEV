package com.sandvik.mysandvik.presentation.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.AccountCard
import com.sandvik.mysandvik.designsystem.components.ButtonStyle
import com.sandvik.mysandvik.designsystem.components.SandvikButton
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.SandvikLogo
import com.sandvik.mysandvik.designsystem.components.SandvikSearchField
import com.sandvik.mysandvik.designsystem.components.SandvikTextField
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.designsystem.theme.SystemBarIcons
import org.koin.compose.viewmodel.koinViewModel

/** Shows the sign-in flow (A1 to A5b) until it is [SignInStep.Done], then renders [content]. */
@Composable
fun SignInGate(
    viewModel: SignInViewModel = koinViewModel(),
    content: @Composable (onSignOut: () -> Unit) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    if (state.step == SignInStep.Done) {
        content { viewModel.onEvent(SignInEvent.SignOut) }
    } else {
        SignInScreen(state, viewModel::onEvent)
    }
}

@Composable
fun SignInScreen(state: SignInState, onEvent: (SignInEvent) -> Unit) {
    SystemBarIcons(light = state.step == SignInStep.Splash || state.step == SignInStep.Welcome)
    when (state.step) {
        SignInStep.Splash -> SplashContent()
        SignInStep.Welcome -> WelcomeContent(onEvent)
        SignInStep.Credentials -> CredentialsContent(state, onEvent)
        SignInStep.BiometricOffer -> BiometricOfferContent(onEvent)
        SignInStep.AccountSelection -> AccountSelectionContent(state, onEvent)
        SignInStep.Done -> Unit
    }
}

@Composable
private fun SplashContent() {
    val colors = SandvikTheme.colors
    Column(
        Modifier.fillMaxSize().background(colors.black),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        SandvikLogo(color = colors.white, height = 28.dp)
        BasicText("My Sandvik", style = SandvikTheme.typography.body.copy(color = colors.textOnDarkSecondary))
    }
}

private data class Feature(val icon: SandvikIcon, val label: String)

private val Features = listOf(
    Feature(SandvikIcon.Shop, "Order parts & kits"),
    Feature(SandvikIcon.Fleet, "Track your fleet"),
    Feature(SandvikIcon.Book, "Manuals, even offline"),
    Feature(SandvikIcon.Scan, "Scan barcodes on site"),
)

@Composable
private fun WelcomeContent(onEvent: (SignInEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().background(colors.black).padding(start = 24.dp, end = 24.dp, top = 62.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SandvikLogo(color = colors.white, height = 20.dp)
            Row(
                Modifier.background(colors.darkSurface, RoundedCornerShape(20.dp)).padding(start = 10.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SandvikIconImage(SandvikIcon.Globe, colors.white, size = 16.dp)
                BasicText("English", style = type.footnoteStrong.copy(color = colors.white))
            }
        }
        Spacer(Modifier.weight(1f))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Features.forEach { feature ->
                Row(
                    Modifier.fillMaxWidth().background(colors.darkSurface, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SandvikIconImage(feature.icon, colors.sand, size = 22.dp)
                    BasicText(feature.label, style = type.bodyRegular.copy(color = colors.white))
                }
            }
        }
        BasicText("Your mining operation,\nin your pocket.", style = type.largeTitle.copy(color = colors.white))
        BasicText(
            "Orders, fleet and support from My Sandvik — wherever you work.",
            style = type.bodyRegular.copy(color = colors.textOnDarkSecondary),
        )
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SandvikButton("Sign in", onClick = { onEvent(SignInEvent.SignInClicked) })
            SandvikButton("Create account", onClick = {}, style = ButtonStyle.OutlineOnDark)
            BasicText(
                "Continue as guest",
                style = type.body.copy(color = colors.textOnDarkSecondary, textAlign = TextAlign.Center),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CredentialsContent(state: SignInState, onEvent: (SignInEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(Modifier.fillMaxSize().background(colors.white)) {
        Column(Modifier.fillMaxWidth().padding(top = 54.dp)) {
            BasicText(
                "Cancel",
                style = type.bodyRegular.copy(color = colors.blue),
                modifier = Modifier
                    .clickable { onEvent(SignInEvent.CancelSignIn) }
                    .padding(start = 16.dp, top = 8.dp, bottom = 10.dp),
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SandvikLogo(color = colors.black, height = 20.dp)
            BasicText("Sign in", style = type.title.copy(color = colors.black))
            BasicText("Sign in with your email address", style = type.body.copy(color = colors.textSecondary))
            SandvikTextField("Email address", state.email, { onEvent(SignInEvent.EmailChanged(it)) }, hasError = state.error != null)
            SandvikTextField("Password", state.password, { onEvent(SignInEvent.PasswordChanged(it)) }, isPassword = true, hasError = state.error != null)
            if (state.error != null) {
                BasicText(state.error.message(), style = type.footnote.copy(color = colors.red))
            }
            BasicText("Forgot your password?", style = type.body.copy(color = colors.blue))
            SandvikButton(
                label = if (state.isLoading) "Signing in…" else if (state.error != null) "Try again" else "Sign in",
                onClick = { if (!state.isLoading) onEvent(SignInEvent.SubmitCredentials) },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(1.dp).background(colors.border))
                BasicText("or", style = type.footnote.copy(color = colors.textTertiary))
                Box(Modifier.weight(1f).height(1.dp).background(colors.border))
            }
            SandvikButton("Sign in with company account (SSO)", onClick = { onEvent(SignInEvent.SubmitCredentials) }, style = ButtonStyle.Outline)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
                BasicText("Don't have an account?", style = type.body.copy(color = colors.textSecondary))
                BasicText("Sign up now", style = type.body.copy(color = colors.blue))
            }
        }
    }
}

private fun SignInError.message() = when (this) {
    SignInError.InvalidCredentials -> "Incorrect email or password. Check your details and try again."
    SignInError.Unavailable -> "Sign-in is unavailable right now. Please try again."
}

@Composable
private fun BiometricOfferContent(onEvent: (SignInEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().background(colors.white).padding(start = 24.dp, end = 24.dp, top = 54.dp, bottom = 50.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(120.dp).background(colors.blueTint, CircleShape), contentAlignment = Alignment.Center) {
            SandvikIconImage(SandvikIcon.Faceid, colors.blue, size = 56.dp)
        }
        BasicText("Sign in faster with Face ID", style = type.title.copy(color = colors.black, textAlign = TextAlign.Center))
        BasicText(
            "Use Face ID instead of your password next time you open My Sandvik. You can change this anytime in My Account.",
            style = type.bodyRegular.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
        )
        Spacer(Modifier.weight(1f))
        SandvikButton("Enable Face ID", onClick = { onEvent(SignInEvent.EnableBiometric) })
        SandvikButton("Not now", onClick = { onEvent(SignInEvent.DeclineBiometric) }, style = ButtonStyle.Secondary)
    }
}

@Composable
private fun AccountSelectionContent(state: SignInState, onEvent: (SignInEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(Modifier.fillMaxSize().background(colors.background)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 62.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BasicText("Select account", style = type.largeTitle.copy(color = colors.black))
            BasicText(
                "You have access to ${state.accounts.size} customer accounts. You can switch anytime from the Home screen.",
                style = type.body.copy(color = colors.textSecondary),
            )
            SandvikSearchField(state.accountQuery, { onEvent(SignInEvent.AccountQueryChanged(it)) }, "Search accounts")
            state.visibleAccounts.forEach { account ->
                AccountCard(
                    name = account.name,
                    customerCode = account.customerCode,
                    location = account.location,
                    selected = account.id == state.selectedAccountId,
                    onClick = { onEvent(SignInEvent.AccountSelected(account.id)) },
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SandvikIconImage(SandvikIcon.Help, colors.blue, size = 18.dp)
                BasicText("Don't see your account? Contact support", style = type.body.copy(color = colors.blue))
            }
        }
        Column(
            Modifier.fillMaxWidth().background(colors.background).padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicText(
                "Signed in as ${state.signedInAs}",
                style = type.footnote.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
                modifier = Modifier.fillMaxWidth(),
            )
            SandvikButton("Continue", onClick = { onEvent(SignInEvent.ContinueWithAccount) })
            Box(
                Modifier.fillMaxWidth().height(44.dp).clickable { onEvent(SignInEvent.SignOut) },
                contentAlignment = Alignment.Center,
            ) {
                BasicText("Sign out and use another account", style = type.bodyStrong.copy(color = colors.blue))
            }
        }
    }
}
