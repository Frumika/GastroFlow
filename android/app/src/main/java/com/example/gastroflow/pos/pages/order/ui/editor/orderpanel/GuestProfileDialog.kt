package com.example.gastroflow.pos.pages.order.ui.editor.orderpanel

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import com.example.gastroflow.pos.entities.order.model.localPhoneDigits
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.GuestProfile
import com.example.gastroflow.pos.entities.order.model.NewGuestProfile
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.ui.Segments
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType

@Composable
internal fun GuestProfileDialog(guest: Guest, profiles: List<GuestProfile>, onAction: (OrderAction) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(if (guest.profileName == null) 0 else 1) }
    var name by rememberSaveable { mutableStateOf("") }
    var surname by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf("") }
    val draft = NewGuestProfile(name, surname, phone)
    val dismiss = { onAction(OrderAction.CloseGuestProfile) }
    val c = Theme.color

    Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.imePadding().padding(16.dp).width(520.dp)
            .background(c.backgroundPrimary, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Профиль гостя", color = c.fontTertiary, style = Theme.typography.labelLarge.copy(fontSize = 23.sp))
            Text(guest.displayName, color = c.fontDisabled, style = Theme.typography.labelSmall,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Segments(listOf("Новый", "Выбрать"), tab) { tab = it }
            if (tab == 0) {
                ProfileField("Имя", name) { name = it }
                ProfileField("Фамилия (необязательно)", surname) { surname = it }
                ProfileField("Номер телефона", phone, phoneField = true) { input ->
                    if (phone.length < 10 || input.length <= 10 || input.length - phone.length > 1) {
                        input.localPhoneDigits()?.let { phone = it }
                    }
                }
                if (phone.isNotEmpty() && !draft.validPhone) {
                    Text("Введите 10 цифр после +7 или оставьте поле пустым", color = c.fontAccent,
                        style = Theme.typography.labelSmall)
                }
            } else {
                ProfileField("Поиск по имени или телефону", search) { search = it }
                val results = remember(search, profiles) { profiles.filter { it.matches(search) } }
                if (results.isEmpty()) {
                    Text(if (profiles.isEmpty()) "Профилей пока нет. Создайте первый во вкладке «Новый»."
                        else "Гости не найдены", color = c.fontDisabled, style = Theme.typography.labelSmall)
                } else {
                    key(search) {
                        LazyColumn(Modifier.heightIn(max = 264.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(results, key = { it.id }) { profile ->
                                Column(Modifier.fillMaxWidth().background(c.graphicQuadruple, RoundedCornerShape(12.dp))
                                    .clickable(interactionSource = null, indication = null, role = Role.Button) {
                                        onAction(OrderAction.SetGuestProfile(guest.number, profile.id))
                                    }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(profile.fullName, color = c.fontTertiary, style = Theme.typography.labelMedium)
                                    if (profile.phone.isNotBlank()) {
                                        Text(profile.phone.displayGuestPhone(), color = c.fontDisabled,
                                            style = Theme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppButton("Отмена", dismiss, Modifier.weight(1f), size = ComponentSize.Small, type = ButtonType.Neutral)
                if (tab == 0) {
                    AppButton("Добавить", {
                        onAction(OrderAction.SetGuestProfile(guest.number, null, draft))
                    }, Modifier.weight(1.5f), size = ComponentSize.Small, enabled = draft.valid)
                } else if (guest.profileName != null) {
                    AppButton("Отвязать профиль", {
                        onAction(OrderAction.SetGuestProfile(guest.number, null))
                    }, Modifier.weight(1.5f), size = ComponentSize.Small, type = ButtonType.Secondary)
                }
            }
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String, phoneField: Boolean = false, change: (String) -> Unit) {
    val c = Theme.color
    val style = Theme.typography.labelSmall
    val shape = RoundedCornerShape(12.dp)
    var focused by remember { mutableStateOf(false) }
    BasicTextField(
        value = value, onValueChange = { change(it.replace('\n', ' ').replace('\r', ' ')) },
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = label }
            .onFocusChanged { focused = it.isFocused }
            .background(c.searchBackground, shape)
            .border(if (focused) 2.dp else 1.dp, if (focused) c.graphicPrimary else c.fontDisabled, shape),
        singleLine = true,
        visualTransformation = if (phoneField) GuestPhoneMask else VisualTransformation.None,
        keyboardOptions = if (phoneField) KeyboardOptions(keyboardType = KeyboardType.Phone)
            else KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        textStyle = style.copy(color = c.fontTertiary),
        cursorBrush = SolidColor(c.graphicPrimary),
        decorationBox = { input ->
            Row(Modifier.heightIn(min = 54.dp).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                val showPrefix = phoneField && focused && value.isEmpty()
                if (showPrefix) Text("+7", color = c.fontTertiary, style = style)
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty() && !showPrefix) {
                        Text(if (phoneField) "$label (необязательно)" else label, color = c.fontDisabled, style = style)
                    }
                    input()
                }
            }
        },
    )
}
