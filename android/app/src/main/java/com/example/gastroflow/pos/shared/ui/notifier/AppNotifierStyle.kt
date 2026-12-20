package com.example.gastroflow.pos.shared.ui.notifier

import androidx.compose.runtime.Composable
import com.example.gastroflow.pos.shared.theme.Theme

internal object AppNotifierStyle {
    @Composable
    fun colors(type: NoticeType) = with(Theme.color) {
        when (type) {
            NoticeType.Info -> fontSecondary to graphicSecondary
            NoticeType.Success -> fontPositive to graphicPositive
            NoticeType.Warning -> fontWarning to graphicWarning
            NoticeType.Error -> fontAccent to graphicAccent
        }
    }
}
