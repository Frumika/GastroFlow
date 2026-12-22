package com.example.gastroflow.pos.pages.login.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.pages.login.model.LoginUiState
import com.example.gastroflow.pos.pages.login.model.PIN_LENGTH
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.numpadbutton.NumpadButton
import com.example.gastroflow.pos.shared.ui.numpadbutton.NumpadButtonType
import com.example.gastroflow.pos.widgets.header.ui.AppHeaderStyle
import com.example.gastroflow.pos.widgets.header.ui.logo.LogoStyle

@Composable
internal fun LoginScreen(
    registerLabel: String?,
    state: LoginUiState,
    onDigit: (Int) -> Unit,
    onReset: () -> Unit,
    onErase: () -> Unit,
) {
    Scaffold(
        containerColor = Theme.color.backgroundSecondary,
        topBar = { LoginHeader(registerLabel) },
    ) { padding ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val keyHeight = ((maxHeight - 336.dp) / 4).coerceIn(52.dp, 82.dp)
            Column(
                Modifier
                    .widthIn(max = LoginStyle.cardWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .background(Theme.color.backgroundPrimary, LoginStyle.cardShape)
                    .padding(
                        horizontal = if (maxWidth < 480.dp) 16.dp else 48.dp, vertical = 36.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Вход сотрудника", style = LoginStyle.title,
                    color = Theme.color.fontTertiary, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                PinStatus(state)
                Spacer(Modifier.height(36.dp))
                Keypad(keyHeight, onDigit, onReset, onErase)
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = Theme.color.graphicDisabled)
                Spacer(Modifier.height(26.dp))
                Text(
                    "Вход после ввода четвёртой цифры",
                    style = LoginStyle.footer,
                    color = Theme.color.fontDisabled, textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LoginHeader(registerLabel: String?) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(AppHeaderStyle.backgroundColor)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .heightIn(min = 72.dp)
            .padding(horizontal = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("GastroFlow", style = LogoStyle.textStyle, color = Theme.color.fontSecondary)
        registerLabel?.let {
            Text(it, style = Theme.typography.labelSmall, color = Theme.color.fontDisabled,
                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PinStatus(state: LoginUiState) {
    val colors = Theme.color
    Text(
        state.error ?: if (state.invalidPin) "Код введен неправильно" else "Введите личный PIN-код из $PIN_LENGTH цифр",
        modifier = Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            if (!state.invalidPin) stateDescription = "Введено ${state.digitCount} из $PIN_LENGTH"
        },
        style = LoginStyle.hint,
        color = if (state.invalidPin) colors.fontAccent else colors.fontDisabled,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(26.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
        repeat(PIN_LENGTH) { index ->
            val dot = Modifier.size(LoginStyle.dotSize)
            Spacer(
                when {
                    state.invalidPin -> dot.background(colors.fontAccent, CircleShape)
                    index < state.digitCount -> dot.background(colors.graphicPrimary, CircleShape)
                    else -> dot.border(2.dp, colors.fontDisabled.copy(alpha = 0.65f), CircleShape)
                }
            )
        }
    }
}

@Composable
private fun Keypad(height: Dp, onDigit: (Int) -> Unit, onReset: () -> Unit, onErase: () -> Unit) {
    val spacing = Arrangement.spacedBy(LoginStyle.keySpacing)

    Column(verticalArrangement = spacing) {
        repeat(3) { row ->
            Row(horizontalArrangement = spacing) {
                repeat(3) { column ->
                    val digit = row * 3 + column + 1
                    NumpadButton(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(height),
                        text = digit.toString(),
                        type = NumpadButtonType.Digit,
                        size = ComponentSize.Large,
                        onClick = { onDigit(digit) })
                }
            }
        }
        Row(horizontalArrangement = spacing) {
            NumpadButton(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(height),
                text = "Сбросить",
                type = NumpadButtonType.TextPrimary,
                onClick = onReset
            )
            NumpadButton(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(height),
                text = "0",
                type = NumpadButtonType.Digit,
                size = ComponentSize.Large,
                onClick = { onDigit(0) })
            NumpadButton(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(height),
                text = "Стереть",
                type = NumpadButtonType.TextSecondary,
                onClick = onErase
            )
        }
    }
}
