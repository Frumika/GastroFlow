package com.example.gastroflow.pos.shared.theme.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color


@Immutable
data class AppColor(

    val backgroundPrimary: Color,
    val backgroundSecondary: Color,
    val searchBackground: Color,
    val selectionBackground: Color,


    val graphicPrimary: Color,
    val graphicPrimaryActive: Color,

    val graphicSecondary: Color,
    val graphicSecondaryActive: Color,

    val graphicTertiary: Color,
    val graphicTertiaryActive: Color,

    val graphicQuadruple: Color,
    val graphicQuadrupleActive: Color,

    val graphicWarning: Color,
    val graphicWarningActive: Color,

    val graphicPositive: Color,
    val graphicPositiveActive: Color,

    val graphicAccent: Color,
    val graphicAccentActive: Color,

    val graphicDisabled: Color,


    val fontPrimary: Color,
    val fontSecondary: Color,
    val fontTertiary: Color,
    val fontQuadruple: Color,
    val fontAccent: Color,
    val fontDisabled: Color,
    val fontPositive: Color,
    val fontWarning: Color,


    val iconPrimary: Color
)