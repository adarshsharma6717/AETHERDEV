package com.sandvik.mysandvik.designsystem.theme

import androidx.compose.runtime.Composable

/** Sets the status bar icon colour: light icons for dark screens, dark icons for light ones. */
@Composable
expect fun SystemBarIcons(light: Boolean)
