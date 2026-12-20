package com.example.gastroflow.pos.shared.ui.notifier

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme
import kotlinx.coroutines.delay

enum class NoticeType(val title: String, val symbol: String) {
    Info("Информация", "i"),
    Success("Готово", "✓"),
    Warning("Предупреждение", "!"),
    Error("Ошибка", "×"),
}

// Каждое нажатие, включая повторное, запускает новый отсчёт времени.
internal class Notice(val message: String, val type: NoticeType)

@Stable
class AppNotifier {
    internal var current by mutableStateOf<Notice?>(null)
        private set

    fun show(message: String, type: NoticeType = NoticeType.Info) {
        current = Notice(message, type)
    }

    internal fun dismiss(notice: Notice) {
        if (current === notice) current = null
    }
}

val LocalNotifier = staticCompositionLocalOf<AppNotifier> { error("AppNotifierHost is missing") }

@Composable
fun AppNotifierHost(content: @Composable () -> Unit) {
    val notifier = remember { AppNotifier() }
    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalNotifier provides notifier, content = content)
        val current = notifier.current
        val accessibility = LocalAccessibilityManager.current
        LaunchedEffect(current) {
            if (current == null) return@LaunchedEffect
            val duration = when (current.type) {
                NoticeType.Info, NoticeType.Success -> 2500L
                NoticeType.Warning, NoticeType.Error -> 5000L
            }
            delay(accessibility?.calculateRecommendedTimeoutMillis(
                originalTimeoutMillis = duration,
                containsIcons = true,
                containsText = true,
                containsControls = true,
            ) ?: duration)
            notifier.dismiss(current)
        }
        AnimatedContent(
            targetState = current,
            modifier = Modifier.align(Alignment.Center).safeDrawingPadding().imePadding(),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentAlignment = Alignment.Center,
            label = "App notice",
        ) { notice ->
            if (notice != null) NoticeCard(notice) { notifier.dismiss(notice) }
        }
    }
}

@Composable
private fun NoticeCard(notice: Notice, dismiss: () -> Unit) {
    val colors = Theme.color
    val accent = when (notice.type) {
        NoticeType.Info -> colors.fontSecondary
        NoticeType.Success -> colors.fontPositive
        NoticeType.Warning -> colors.fontWarning
        NoticeType.Error -> colors.fontAccent
    }
    Surface(
        modifier = Modifier.padding(24.dp).widthIn(max = 440.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(18.dp),
        color = colors.backgroundPrimary,
        shadowElevation = 12.dp,
    ) {
        Row(
            Modifier.clickable(onClickLabel = "Закрыть уведомление", onClick = dismiss)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).background(accent.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(notice.type.symbol, color = accent, style = Theme.typography.labelLarge)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(notice.type.title, color = accent, style = Theme.typography.labelSmall)
                Text(notice.message, color = colors.fontTertiary, style = Theme.typography.labelMedium)
            }
        }
    }
}
