package com.sandvik.mysandvik

import androidx.compose.runtime.Composable
import com.sandvik.mysandvik.data.mock.mockDataModule
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.presentation.presentationModule
import com.sandvik.mysandvik.presentation.shell.ShellScreen
import com.sandvik.mysandvik.presentation.signin.SignInGate
import org.koin.compose.KoinApplication

@Composable
fun App() {
    KoinApplication(application = { modules(mockDataModule, presentationModule) }) {
        SandvikTheme {
            SignInGate { onSignOut -> ShellScreen(onSignOut = onSignOut) }
        }
    }
}
