package com.inator.calculator.extensions

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyDecimalInputTest {

    @Test
    fun acceptsCommaAndPointAsDecimalSeparatorsAndGermanGrouping() {
        assertTrue("12,34".isValidNumber())
        assertTrue("12.34".isValidNumber())
        assertTrue("12,".isValidNumber())
        assertTrue("12.".isValidNumber())
        assertTrue("1.000,00".isValidNumber())
        assertTrue("1.234.567,89".isValidNumber())
        assertFalse("10.00,00".isValidNumber())
        assertFalse("0,0.0".isValidNumber())
        assertFalse("12,3,4".isValidNumber())
    }

    @Test
    fun normalizesDecimalSeparatorsAndGermanGroupingForCalculation() {
        assertEquals(12.34, "12,34".toDecimalValue()!!, 0.000001)
        assertEquals(12.34, "12.34".toDecimalValue()!!, 0.000001)
        assertEquals(1000.0, "1.000,00".toDecimalValue()!!, 0.000001)
        assertEquals(1234567.89, "1.234.567,89".toDecimalValue()!!, 0.000001)
    }

    @Test
    fun addsZeroBeforeLeadingCommaOrPoint() {
        assertEquals("0,5", ",5".handleStartingDecimal())
        assertEquals("0.5", ".5".handleStartingDecimal())
    }

    @Test
    fun formatsResultUsingDeviceLocale() {
        assertEquals("12,34", 12.34.formatCurrencyAmount(Locale.GERMANY))
        assertEquals("12.34", 12.34.formatCurrencyAmount(Locale.US))
    }
}
