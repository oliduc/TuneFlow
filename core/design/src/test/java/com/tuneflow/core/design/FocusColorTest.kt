package com.tuneflow.core.design

import org.junit.Assert.assertTrue
import org.junit.Test

class FocusColorTest {
    @Test
    fun `the focus outline stands out on every theme`() {
        TuneFlowThemes.all.forEach { theme ->
            val scheme = theme.colorScheme
            listOf(scheme.background, scheme.surface, scheme.surfaceVariant).forEach { behind ->
                assertTrue(theme.displayName, calculateContrastRatio(TuneFlowFocusColor, behind) >= 3.0)
            }
        }
    }
}
