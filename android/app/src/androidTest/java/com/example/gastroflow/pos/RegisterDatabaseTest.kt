package com.example.gastroflow.pos

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.database.tables.*
import com.example.gastroflow.pos.entities.employee.data.EmployeeRepository
import com.example.gastroflow.pos.entities.menu.data.MenuRepository
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.entities.order.model.Payment
import com.example.gastroflow.pos.entities.order.model.PaymentRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RegisterDatabaseTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun twoEmployeesShareShiftAndKeepDistinctOrderAndPaymentAttribution() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val employees = EmployeeRepository(db, context)
            val first = employees.start(2).employee
            employees.setDark(first.id, true)
            var actor = ShiftEmployeeRow(first.shiftId, first.id)
            val orders = OrderRepository(db) { actor }
            assertEquals((1..20).toList(), orders.tables.first())
            val id = orders.create(first.fullName)
            orders.editor(id).add("coffee", "Кофе", 15000)
            employees.finish(first, closeShift = false)
            val second = employees.start(3).employee
            assertEquals(first.shiftId, second.shiftId)
            actor = ShiftEmployeeRow(second.shiftId, second.id)
            val order = requireNotNull(orders.observe(id).first())
            orders.pay(order, PaymentRequest(null, 0, Payment.Cash, 15000))
            val saved = requireNotNull(db.order().read(id))
            assertEquals(first.id, saved.order.employeeId)
            assertEquals(second.id, saved.payments.single().employeeId)
            assertEquals(first.shiftId, saved.payments.single().shiftId)
            val events = orders.history(id).first()
            assertEquals(listOf("ORDER_CREATE", "LINE_ADD", "PAYMENT_COMPLETE", "STATUS_Placed"), events.map { it.action })
            assertEquals(listOf(first.id, first.id, second.id, second.id), events.map { it.employeeId })
            employees.finish(second, closeShift = true)
            assertNull(db.register().openShift(LOCAL_REGISTER))
            val next = EmployeeRepository(db, context).start(first.id)
            assertNotEquals(first.shiftId, next.employee.shiftId)
            assertTrue(next.darkTheme)
        } finally {
            db.close()
        }
    }

    @Test
    fun categoryMembershipSurvivesSeedingAndKeepsModifiers() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val menu = MenuRepository(db.menu())
            menu.seed()
            db.menu().insertCategories(listOf(CategoryRow("Завтраки", 10)))
            db.menu().link(listOf(DishCategoryRow("burger", "Завтраки")))
            menu.seed()
            assertTrue("Завтраки" in menu.categories.first())
            val burger = menu.dishes("Завтраки").first().single()
            assertTrue(burger.groups.isNotEmpty())
            assertEquals(burger, menu.dishes("Бургеры").first().single())
            assertTrue(burger in menu.dishes("Все").first())
            assertFalse(burger in menu.dishes("Напитки").first())
        } finally {
            db.close()
        }
    }
}
