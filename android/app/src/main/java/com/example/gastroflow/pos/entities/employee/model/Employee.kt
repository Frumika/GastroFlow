package com.example.gastroflow.pos.entities.employee.model

data class Employee(
    val id: Long,
    val name: String,
    val surname: String,
    val role: String,
    val shiftStartTime: String,
    val shiftId: Long = 0,
) {
    val fullName: String get() = "$name $surname"
}
