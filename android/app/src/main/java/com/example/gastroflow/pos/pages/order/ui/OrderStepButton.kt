package com.example.gastroflow.pos.pages.order.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderStep
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType

@Composable
internal fun OrderStepButton(
    order: Order,
    step: OrderStep,
    onAction: (OrderAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val (label, type) = when (step) {
        OrderStep.Continue -> "Продолжить" to ButtonType.Warning
        OrderStep.SendToKitchen -> "На кухню" to ButtonType.Secondary
        OrderStep.MarkReady -> "Готов" to ButtonType.Positive
        OrderStep.Issue -> "Выдать" to ButtonType.Secondary
        OrderStep.Pay -> "Оплатить" to ButtonType.Secondary
    }
    AppButton(label, {
        val action = when (step) {
            OrderStep.Continue -> OrderAction.Resume(order)
            OrderStep.Pay -> OrderAction.OpenPayment(order.number)
            else -> OrderAction.Advance(order)
        }
        onAction(action)
    }, modifier, size = ComponentSize.Small, type = type)
}
