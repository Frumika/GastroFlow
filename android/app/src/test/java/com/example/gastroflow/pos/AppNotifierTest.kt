package com.example.gastroflow.pos

import com.example.gastroflow.pos.shared.ui.notifier.AppNotifier
import com.example.gastroflow.pos.shared.ui.notifier.NoticeType
import org.junit.Assert.*
import org.junit.Test

class AppNotifierTest {
    @Test
    fun replacingMessageIgnoresDismissalFromPreviousTimer() {
        val notifier = AppNotifier()
        assertNull(notifier.current)
        notifier.show("Первое")
        val first = requireNotNull(notifier.current)
        assertEquals(NoticeType.Info, first.type)
        notifier.show("Ошибка записи", NoticeType.Error)
        notifier.dismiss(first)
        val second = requireNotNull(notifier.current)
        assertEquals(NoticeType.Error, second.type)
        assertEquals("Ошибка записи", second.message)
        notifier.dismiss(second)
        assertNull(notifier.current)
    }

    @Test
    fun repeatingTheSameMessageRestartsItsLifetime() {
        val notifier = AppNotifier()
        notifier.show("Проверьте заказ", NoticeType.Warning)
        val first = requireNotNull(notifier.current)
        notifier.show("Проверьте заказ", NoticeType.Warning)
        notifier.dismiss(first)
        assertNotNull(notifier.current)
        assertNotSame(first, notifier.current)
    }
}
