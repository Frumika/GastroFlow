package com.example.gastroflow.pos.entities.employee.data

import com.example.gastroflow.pos.entities.employee.model.Employee
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Только тестовые профили кассы. Реальные учётные данные здесь не хранятся.
internal object DemoEmployees {
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    fun authenticate(pin: String): Employee? {
        val start = LocalTime.now().format(timeFormat)
        return when (pin) {
            "0000" -> Employee("Алексей", "Орлов", "Владелец", start)
            "1234" -> Employee("Анна", "Котова", "Кассир", start)
            "1111" -> Employee("Илья", "Соколов", "Кассир", start)
            else -> null
        }
    }
}
