package com.example.gastroflow.pos.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.GastroFlowPOSTheme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType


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
    var counter by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier,
    ) {
        Text(
            text = "GastroFlow POS",
        )

        AppButton(
            text = "Демо1: $counter",
            size = ComponentSize.Medium,
            type = ButtonType.Primary,
            onClick = { counter++ }
        )

        Spacer(Modifier.height(10.dp))

        AppButton(
            text = "Демо2: $counter",
            size = ComponentSize.Large,
            type = ButtonType.Secondary,
            onClick = { counter++ }
        )

        Spacer(Modifier.height(10.dp))

        AppButton(
            text = "Демо3: $counter",
            size = ComponentSize.Small,
            onClick = { counter++ }
        )

        Spacer(Modifier.height(10.dp))

        AppButton(
            text = "Демо4: $counter",
            onClick = { counter++ }
        )
    }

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