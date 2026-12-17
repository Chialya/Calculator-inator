package com.inator.calculator.repository

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ExtensionsTest {

    @Test
    fun convertsDegreesToRadiansWithoutExpressionParser() {
        val result = convertUnitValue("180", 1.0, Math.PI / 180.0)!!.toDouble()
        assertEquals(Math.PI, result, 1e-12)
    }

    @Test
    fun acceptsCommaDecimalInputForUnitConversions() {
        assertEquals("3.141592653589793", convertUnitValue("180,0", 1.0, Math.PI / 180.0))
    }

    @Test
    fun ignoresIncompleteOrInvalidUnitConversionInput() {
        assertEquals(null, convertUnitValue("-", 1.0, 2.0))
        assertEquals(null, convertUnitValue("1", 0.0, 2.0))
    }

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

    @Test
    fun scientificDisplayIsEvaluable() {
        assertEquals("1.23*10^(-4)", "1.23×10⁻⁴".toExpression())
        assertEquals("2*10^(12)*3", "2×10¹²×3".toExpression())
    }

    @Test
    fun squareRootAppliesOnlyToFollowingNumber() {
        assertEquals("SQRT(49)+1", "√49+1".toExpression())
        assertEquals("(2^5+SQRT(49)+LOG(E))/(FACT(3)+1)", "(2^5+√49+ln(e))÷(3!+1)".toExpression())
    }
}
