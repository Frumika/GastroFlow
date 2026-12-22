package com.example.gastroflow.pos.entities.employee.data

import com.example.gastroflow.pos.database.tables.EmployeeRow

// В коде остаются только начальное наполнение и демонстрационная проверка PIN.
internal object DemoEmployees {
    val rows = listOf(
        EmployeeRow(1, "Алексей", "Орлов", "Владелец"),
        EmployeeRow(2, "Анна", "Котова", "Кассир"),
        EmployeeRow(3, "Илья", "Соколов", "Кассир"),
    )

    fun idFor(pin: String): Long? = when (pin) {
        "0000" -> 1L
        "1234" -> 2L
        "1111" -> 3L
        else -> null
    }
}
