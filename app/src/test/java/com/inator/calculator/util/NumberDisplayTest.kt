package com.inator.calculator.util

import com.inator.calculator.util.DisplayPrecision.MAX
import com.inator.calculator.util.DisplayPrecision.NORMAL
import com.inator.calculator.util.DisplayPrecision.SHORT
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.math.MathContext

class NumberDisplayTest {
    private val mc = MathContext(68)
    private fun div(a: Int, b: Int) = BigDecimal(a).divide(BigDecimal(b), mc)

    @Test
    fun oneThirdIsPeriodicInAllModes() {
        for (p in DisplayPrecision.entries) {
            val d = NumberDisplay.format(div(1, 3), p)
            assertEquals("0.33", d.text)
            assertEquals(2 until 4, d.overline)
        }
    }

    @Test
    fun oneSixthHasPrefixBeforePeriod() {
        val d = NumberDisplay.format(div(1, 6), NORMAL)
        assertEquals("0.166", d.text)
        assertEquals(3 until 5, d.overline)
        assertEquals("0.17", NumberDisplay.format(div(1, 6), SHORT).text)
    }

    @Test
    fun longPeriodFallsBackToRoundingWhenTooLong() {
        assertEquals("0.1428571429", NumberDisplay.format(div(1, 7), NORMAL).text)
        val max = NumberDisplay.format(div(1, 7), MAX)
        assertEquals("0.142857142857", max.text)
    }

    @Test
    fun negativePeriodic() {
        assertEquals("-0.66", NumberDisplay.format(div(-2, 3), NORMAL).text)
    }

    @Test
    fun terminatingNumbersStayPlain() {
        val d = NumberDisplay.format(BigDecimal("12.5"), NORMAL)
        assertEquals("12.5", d.text)
        assertNull(d.overline)
        assertEquals("0", NumberDisplay.format(BigDecimal.ZERO, NORMAL).text)
    }

    @Test
    fun roundingPerMode() {
        val sqrt2 = BigDecimal(2).sqrt(mc)
        assertEquals("1.41", NumberDisplay.format(sqrt2, SHORT).text)
        assertEquals("1.414213562", NumberDisplay.format(sqrt2, NORMAL).text)
    }

    @Test
    fun scientificForLargeAndSmall() {
        assertEquals("1.23456789×10¹²", NumberDisplay.format(BigDecimal("1234567890123"), NORMAL).text)
        assertEquals("1.23×10⁻⁴", NumberDisplay.format(BigDecimal("0.000123"), SHORT).text)
        assertEquals("0.000123", NumberDisplay.format(BigDecimal("0.000123"), NORMAL).text)
        assertEquals("1.5×10⁻⁸", NumberDisplay.format(BigDecimal("0.000000015"), NORMAL).text)
    }
}
