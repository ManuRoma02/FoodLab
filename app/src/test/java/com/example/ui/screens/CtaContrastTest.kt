package com.example.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CtaContrastTest {

    private fun contrastRatio(l1: Float, l2: Float): Float {
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    @Test
    fun thresholdSwitchesAtWcagCrossoverPoint() {
        assertEquals(Color.White, ctaContentColorForLuminance(0.178f))
        assertEquals(Color.White, ctaContentColorForLuminance(0.179f))
        assertEquals(Color.Black, ctaContentColorForLuminance(0.180f))
    }

    @Test
    fun redOverTargetUsesBlackInkWithWcagAA() {
        val red = Color(0xFFEF4444)
        val ink = ctaContentColorFor(red)
        assertEquals(Color.Black, ink)
        val ratio = contrastRatio(red.luminance(), ink.luminance())
        assertTrue("Expected contrast >= 4.5 on #EF4444, got $ratio", ratio >= 4.5f)
    }

    @Test
    fun emeraldCtaUsesBlackInkWithWcagAA() {
        val emerald = Color(0xFF30D158)
        val ink = ctaContentColorFor(emerald)
        assertEquals(Color.Black, ink)
        val ratio = contrastRatio(emerald.luminance(), ink.luminance())
        assertTrue("Expected contrast >= 4.5 on #30D158, got $ratio", ratio >= 4.5f)
    }

    @Test
    fun allLuminancesAchieveAtLeastWcagAAContrast() {
        for (i in 0..1000) {
            val l = i / 1000f
            val ink = ctaContentColorForLuminance(l)
            val ratio = contrastRatio(l, ink.luminance())
            assertTrue("Luminance $l with ink $ink gave contrast $ratio < 4.5", ratio >= 4.5f)
        }
    }
}
