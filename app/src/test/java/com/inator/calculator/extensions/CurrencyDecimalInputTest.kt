package com.inator.calculator.extensions

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyDecimalInputTest {

    @Test
    fun acceptsOnlyOneManuallyEnteredDecimalSeparator() {
        assertTrue("12,34".isValidNumber())
        assertTrue("12.34".isValidNumber())
        assertTrue("12,".isValidNumber())
        assertTrue("12.".isValidNumber())
        assertTrue(",5".isValidNumber())
        assertTrue(".5".isValidNumber())
        assertFalse("1.000,00".isValidNumber())
        assertFalse("10.00,00".isValidNumber())
        assertFalse("0,0.0".isValidNumber())
        assertFalse("12,3,4".isValidNumber())
    }

    @Test
    fun normalizesEitherDecimalSeparatorForCalculation() {
        assertEquals(12.34, "12,34".toDecimalValue()!!, 0.000001)
        assertEquals(12.34, "12.34".toDecimalValue()!!, 0.000001)
    }

    @Test
    fun addsZeroBeforeLeadingCommaOrPoint() {
        assertEquals("0,5", ",5".handleStartingDecimal())
        assertEquals("0.5", ".5".handleStartingDecimal())
    }

    @Test
    fun automaticallyGroupsInputUsingDeviceLocale() {
        assertEquals("1.234,56", "1234,56".formatCurrencyInput(Locale.GERMANY))
        assertEquals("1.000,00", "1000".formatCurrencyInput(Locale.GERMANY))
        assertEquals("1.234,00", "1234".formatCurrencyInput(Locale.GERMANY))
        assertEquals("1.234,56", "1234.56".formatCurrencyInput(Locale.GERMANY))
        assertEquals("1,234.56", "1234.56".formatCurrencyInput(Locale.US))
    }

    @Test
    fun formatsResultUsingDeviceLocale() {
        assertEquals("12,34", 12.34.formatCurrencyAmount(Locale.GERMANY))
        assertEquals("1.234,00", 1234.0.formatCurrencyAmount(Locale.GERMANY))
        assertEquals("1,20", 1.2.formatCurrencyAmount(Locale.GERMANY))
        assertEquals("12.34", 12.34.formatCurrencyAmount(Locale.US))
        assertEquals("1,234.00", 1234.0.formatCurrencyAmount(Locale.US))
        assertEquals("1.20", 1.2.formatCurrencyAmount(Locale.US))
    }
}
