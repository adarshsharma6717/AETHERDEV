package com.sandvik.mysandvik.designsystem.components

import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme

@Composable
fun SandvikTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    hasError: Boolean = false,
    keyboardType: KeyboardType? = null,
) {
    val colors = SandvikTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicText(label, style = SandvikTheme.typography.footnoteStrong.copy(color = colors.textSecondary))
        val shape = RoundedCornerShape(12.dp)
        Box(
            Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(colors.white, shape)
                .border(1.dp, if (hasError) colors.red else colors.border, shape)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = SandvikTheme.typography.bodyRegular.copy(color = colors.black),
                cursorBrush = SolidColor(colors.blue),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType ?: if (isPassword) KeyboardType.Password else KeyboardType.Email,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun SandvikSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    containerColor: Color = SandvikTheme.colors.white,
    autoFocus: Boolean = false,
) {
    val colors = SandvikTheme.colors
    val focusRequester = androidx.compose.runtime.remember { androidx.compose.ui.focus.FocusRequester() }
    if (autoFocus) {
        androidx.compose.runtime.LaunchedEffect(Unit) { focusRequester.requestFocus() }
    }
    androidx.compose.foundation.layout.Row(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(containerColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(com.sandvik.mysandvik.designsystem.icons.SandvikIcon.Search, colors.textTertiary, size = 20.dp)
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                BasicText(placeholder, style = SandvikTheme.typography.bodyRegular.copy(color = colors.textTertiary))
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = SandvikTheme.typography.bodyRegular.copy(color = colors.black),
                cursorBrush = SolidColor(colors.blue),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            )
        }
    }
}
