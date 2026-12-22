package com.sandvik.mysandvik.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColors = staticCompositionLocalOf { SandvikColors() }
private val LocalTypography = staticCompositionLocalOf<SandvikTypography> {
    error("SandvikTheme is not provided")
}

object SandvikTheme {
    val colors: SandvikColors
        @Composable @ReadOnlyComposable get() = LocalColors.current

    val typography: SandvikTypography
        @Composable @ReadOnlyComposable get() = LocalTypography.current
}

@Composable
fun SandvikTheme(content: @Composable () -> Unit) {
    val fontFamily = rememberInterFontFamily()
    val typography = remember(fontFamily) { sandvikTypography(fontFamily) }
    CompositionLocalProvider(
        LocalColors provides SandvikColors(),
        LocalTypography provides typography,
        content = content,
    )
}
