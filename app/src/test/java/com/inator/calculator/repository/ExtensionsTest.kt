package com.inator.calculator.repository

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ExtensionsTest {

    @Test
    fun convertsVisibleOperatorsAndPi() {
        assertEquals("2 * 3 / 4 + PI", "2 × 3 ÷ 4 + π".toExpression())
    }

    @Test
    fun convertsTrigonometricFunctionsForRadians() {
        assertEquals("SINR(30)+COSR(60)+TANR(45)", "sin(30)+cos(60)+tan(45)".toExpression())
    }

    @Test
    fun convertsTrigonometricFunctionsForDegrees() {
        assertEquals("SIN(30)+COS(60)+TAN(45)", "sin(30)+cos(60)+tan(45)".toExpression(false))
    }

    @Test
    fun convertsInverseTrigonometricFunctions() {
        assertEquals("ASINR(0.5)+ACOSR(0.5)+ATANR(1)", "sin⁻¹(0.5)+cos⁻¹(0.5)+tan⁻¹(1)".toExpression())
    }

    @Test
    fun convertsSquareRootAndClosesItsParenthesis() {
        assertEquals("SQRT(9)", "√9".toExpression())
    }

    @Test
    fun convertsFactorials() {
        assertEquals("FACT(5)", "5!".toExpression())
    }

    @Test
    fun balancesMissingParentheses() {
        assertEquals("(2+3)", "(2+3".toExpression())
        assertEquals("(2+3)", "2+3)".toExpression())
    }

    @Test
    fun formatsDecimalWithoutScientificNotation() {
        assertEquals("12345678901234567890.25", BigDecimal("12345678901234567890.25").toSimpleString())
        assertEquals("5", BigDecimal("5.0").toSimpleString())
    }
}
