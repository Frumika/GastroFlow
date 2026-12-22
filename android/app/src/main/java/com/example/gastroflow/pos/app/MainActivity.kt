package com.example.gastroflow.pos.app

import android.os.Bundle
import com.example.gastroflow.pos.database.tables.ShiftEmployeeRow
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.entities.employee.data.EmployeeRepository
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gastroflow.pos.app.ui.gastroflowapp.GastroFlowApp
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.entities.menu.data.MenuRepository
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.pages.login.model.LoginViewModel
import com.example.gastroflow.pos.pages.history.model.HistoryViewModel
import com.example.gastroflow.pos.pages.order.model.OrderViewModel

class MainActivity : ComponentActivity() {
    private val loginViewModel by viewModels<LoginViewModel> {
        viewModelFactory {
            initializer { LoginViewModel(EmployeeRepository(database, applicationContext)) }
        }
    }
    private val database by lazy { PosDatabase.get(applicationContext) }
    private val orders by lazy {
        val login = loginViewModel.uiState
        OrderRepository(database) {
            val employee = requireNotNull(login.value.employee)
            ShiftEmployeeRow(employee.shiftId, employee.id)
        }
    }
    private val historyViewModel by viewModels<HistoryViewModel> {
        viewModelFactory { initializer { HistoryViewModel(orders) } }
    }
    private val orderViewModel by viewModels<OrderViewModel> {
        viewModelFactory {
            initializer {
                OrderViewModel(MenuRepository(database.menu()), orders)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val login by loginViewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(login.darkTheme) {
                val bars = WindowCompat.getInsetsController(window, window.decorView)
                bars.isAppearanceLightStatusBars = !login.darkTheme
                bars.isAppearanceLightNavigationBars = !login.darkTheme
            }
            GastroFlowApp(loginViewModel, login, { orderViewModel }, { historyViewModel })
        }
    }
}
