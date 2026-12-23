package com.example.gastroflow.pos.entities.employee.data

import android.content.Context
import androidx.room.withTransaction
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.database.tables.*
import com.example.gastroflow.pos.entities.employee.model.Employee
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class LoginSession(val employee: Employee, val darkTheme: Boolean)

interface EmployeeSessions {
    val registerLabel: Flow<String?>
    suspend fun start(id: Long): LoginSession
    suspend fun setDark(id: Long, dark: Boolean)
    suspend fun finish(employee: Employee)
}

class EmployeeRepository(private val db: PosDatabase, context: Context) : EmployeeSessions {
    private val dao = db.register()
    private val legacy = context.getSharedPreferences("employee_themes", Context.MODE_PRIVATE)

    override val registerLabel =
        dao.observeRegister(LOCAL_REGISTER).onStart { db.withTransaction { initializeRegister() } }
            .map { info ->
                info?.let {
                    if (it.venueName == "GastroFlow") it.registerName else "${it.venueName} · ${it.registerName}"
                }
            }

    private suspend fun initializeRegister() {
        dao.insertVenue(VenueRow(1, "GastroFlow"))
        val inserted = dao.insertRegister(RegisterRow(LOCAL_REGISTER, 1, "Касса № 1"))
        if (inserted != -1L) {
            dao.insertTables((1..DEMO_TABLE_COUNT).map { DiningTableRow(it, 1) })
            dao.insertEmployees(DemoEmployees.rows.map {
                it.copy(darkTheme = legacy.getBoolean("dark_${it.id}", false))
            })
        }
    }

    override suspend fun start(id: Long) = db.withTransaction {
        initializeRegister()
        val row = requireNotNull(dao.employee(id))
        val current = dao.openShift(LOCAL_REGISTER)
        val shift = current ?: run {
            val newShift =
                ShiftRow(registerId = LOCAL_REGISTER, openedAt = System.currentTimeMillis())
            newShift.copy(id = dao.insertShift(newShift))
        }
        dao.joinShift(ShiftEmployeeRow(shift.id, id))
        if (current == null) dao.log(
            ActionRow(
                shiftId = shift.id, employeeId = id, action = "SHIFT_OPEN"
            )
        )
        dao.log(ActionRow(shiftId = shift.id, employeeId = id, action = "LOGIN"))
        val time = Instant.ofEpochMilli(shift.openedAt).atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm"))
        LoginSession(Employee(id, row.name, row.surname, row.role, time, shift.id), row.darkTheme)
    }

    override suspend fun setDark(id: Long, dark: Boolean) = dao.setDark(id, dark)

    override suspend fun finish(employee: Employee) = db.withTransaction {
        val shift = employee.shiftId
        check(dao.close(shift, System.currentTimeMillis()) == 1)
        dao.log(
            ActionRow(
                shiftId = shift, employeeId = employee.id, action = "SHIFT_CLOSE"
            )
        )
    }
}
