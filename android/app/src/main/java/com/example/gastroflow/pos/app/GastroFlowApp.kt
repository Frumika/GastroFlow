package com.example.gastroflow.pos.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.gastroflow.pos.shared.ui.theme.GastroFlowPOSTheme


@Composable
fun GastroFlowApp() {
    GastroFlowPOSTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Demo(Modifier.padding(innerPadding))
        }
    }
}


@Composable
fun Demo(modifier: Modifier = Modifier) {
    Text(
        text = "GastroFlow POS",
        modifier = modifier
    )
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(
    showBackground = true, widthDp = 1280, heightDp = 800
)
@Composable
private fun GastroFlowAppPreview() {
    GastroFlowApp()
}