package com.example.gastroflow.pos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.entities.menu.data.MenuRepository
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.pages.login.model.LoginViewModel
import com.example.gastroflow.pos.pages.order.model.OrderViewModel

class MainActivity : ComponentActivity() {
    private val loginViewModel by viewModels<LoginViewModel>()
    private val orderViewModel by viewModels<OrderViewModel> {
        viewModelFactory {
            initializer {
                val db = PosDatabase.get(applicationContext)
                OrderViewModel(MenuRepository(db.menu()), OrderRepository(db))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GastroFlowApp(loginViewModel) { orderViewModel } }
    }
}
