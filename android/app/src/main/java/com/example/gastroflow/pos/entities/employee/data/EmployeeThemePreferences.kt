package com.example.gastroflow.pos.entities.employee.data

import android.content.Context
import androidx.core.content.edit

interface EmployeeThemePreferences {
    fun isDark(employeeId: Long): Boolean
    fun setDark(employeeId: Long, dark: Boolean)
}

internal class LocalEmployeeThemes(context: Context) : EmployeeThemePreferences {
    private val preferences = context.getSharedPreferences("employee_themes", Context.MODE_PRIVATE)

    override fun isDark(employeeId: Long) = preferences.getBoolean("dark_$employeeId", false)

    override fun setDark(employeeId: Long, dark: Boolean) {
        preferences.edit { putBoolean("dark_$employeeId", dark) }
    }
}
