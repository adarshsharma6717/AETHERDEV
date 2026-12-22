package com.sandvik.mysandvik.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class SandvikColors(
    val black: Color = Color(0xFF111111),
    val darkSurface: Color = Color(0xFF1C1C1C),
    val white: Color = Color(0xFFFFFFFF),
    val background: Color = Color(0xFFF4F4F2),
    val border: Color = Color(0xFFE3E3DF),
    val blue: Color = Color(0xFF2B44E6),
    val blueTint: Color = Color(0xFFEEF0FD),
    val sand: Color = Color(0xFFA8996F),
    val sandTint: Color = Color(0xFFF3F0E7),
    val green: Color = Color(0xFF3E8E5A),
    val greenTint: Color = Color(0xFFE8F3EC),
    val red: Color = Color(0xFFD9553A),
    val textSecondary: Color = Color(0xFF585854),
    val textTertiary: Color = Color(0xFF6F6F6A),
    val textOnDarkSecondary: Color = Color(0xFFB4B4AE),
    val toggleOff: Color = Color(0xFFE9E9EA),
)
