package com.example.gastroflow.pos

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.gastroflow.pos.shared.theme.color.DarkTheme
import org.junit.Assert.assertTrue
import org.junit.Test

class DarkThemeTest {
    @Test
    fun textRemainsLegibleOnDarkSurfacesAndPressedButtons() = with(DarkTheme) {
        fun checkContrast(text: Color, surfaces: List<Color>) {
            for (surface in surfaces) {
                val a = text.luminance()
                val b = surface.luminance()
                val ratio = (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
                assertTrue("Contrast $ratio for $text on $surface", ratio >= 4.5f)
            }
        }
        checkContrast(fontPrimary, listOf(graphicPrimary, graphicPrimaryActive, selectionBackground))
        checkContrast(fontSecondary, listOf(graphicSecondary, graphicSecondaryActive, backgroundPrimary))
        checkContrast(fontTertiary, listOf(backgroundPrimary, backgroundSecondary, graphicQuadruple, searchBackground))
        checkContrast(fontDisabled, listOf(backgroundPrimary, graphicQuadruple, graphicQuadrupleActive, searchBackground))
        checkContrast(fontPositive, listOf(graphicPositive, graphicPositiveActive, backgroundPrimary))
        checkContrast(fontWarning, listOf(graphicWarning, graphicWarningActive, backgroundPrimary))
        checkContrast(fontAccent, listOf(graphicAccent, graphicAccentActive, backgroundPrimary))
    }
}
