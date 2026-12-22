package com.example.gastroflow.pos.entities.order.model

enum class OrderStep { Continue, SendToKitchen, MarkReady, Issue, Pay }

// Выполнение и оплата независимы. Заказ закрывается по последнему из двух событий.
class OrderWorkflow(
    private val status: OrderStatus,
    private val payment: PaymentStatus,
    private val kitchenChanges: Boolean,
) {
    val canEdit get() = !status.historical && payment != PaymentStatus.Paid
    val canCancel get() = canEdit && payment == PaymentStatus.Unpaid
    val tracksKitchenChanges get() = canEdit && when (status) {
        OrderStatus.Cooking, OrderStatus.Ready, OrderStatus.Issued -> true
        else -> false
    }

    // В подробностях открытого заказа редактор доступен отдельной кнопкой.
    val fulfillment: OrderStep? get() = when (status) {
        OrderStatus.Open, OrderStatus.Placed -> OrderStep.SendToKitchen
        OrderStatus.Cooking -> if (kitchenChanges && canEdit) OrderStep.SendToKitchen else OrderStep.MarkReady
        OrderStatus.Ready -> OrderStep.Issue
        OrderStatus.Issued, OrderStatus.Closed, OrderStatus.Cancelled, OrderStatus.Refund -> null
    }

    val primaryAction: OrderStep? get() = when {
        status == OrderStatus.Open && canEdit -> OrderStep.Continue
        status == OrderStatus.Issued && canEdit -> OrderStep.Pay
        else -> fulfillment
    }

    fun next(): OrderStatus? = when (fulfillment) {
        OrderStep.SendToKitchen -> toCooking()
        OrderStep.MarkReady -> OrderStatus.Ready
        OrderStep.Issue -> if (payment == PaymentStatus.Paid) OrderStatus.Closed else OrderStatus.Issued
        OrderStep.Continue, OrderStep.Pay, null -> null
    }

    fun toPlaced(): OrderStatus? = OrderStatus.Placed.takeIf {
        canEdit && (status == OrderStatus.Open || status == OrderStatus.Placed ||
            (status == OrderStatus.Cooking && kitchenChanges))
    }

    fun toCooking(): OrderStatus? =
        OrderStatus.Cooking.takeIf { fulfillment == OrderStep.SendToKitchen }

    fun toCancelled(): OrderStatus? = OrderStatus.Cancelled.takeIf { canCancel }

    fun afterKitchenEdit(original: OrderStatus, changed: Boolean): OrderStatus =
        if (!tracksKitchenChanges) status else if (changed) OrderStatus.Cooking else original

    fun afterPayment(complete: Boolean): OrderStatus = when {
        !canEdit || !complete -> status
        status == OrderStatus.Issued -> OrderStatus.Closed
        status == OrderStatus.Open -> OrderStatus.Placed
        else -> status
    }
}
