package com.example.gastroflow.pos.shared.theme


import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

fun Color.darken(amount: Float): Color {
    return Color.Black
        .copy(alpha = amount)
        .compositeOver(this)
}