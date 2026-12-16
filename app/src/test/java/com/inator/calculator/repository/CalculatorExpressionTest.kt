package com.inator.calculator.repository

import com.ezylang.evalex.Expression
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CalculatorExpressionTest {

    @Test
    fun evaluatesOperatorPrecedence() {
        assertResult("14", "2+3×4")
    }

    @Test
    fun evaluatesParenthesizedExpressions() {
        assertResult("20", "(2+3)×4")
    }

    @Test
    fun evaluatesPowers() {
        assertResult("8", "2^3")
    }

    @Test
    fun evaluatesDivisionWithoutLosingDecimalPrecision() {
        assertResult("2.5", "10÷4")
    }

    @Test
    fun evaluatesSquareRoots() {
        assertResult("3", "√9")
    }

    @Test
    fun evaluatesFactorials() {
        assertResult("120", "5!")
    }

    private fun assertResult(expected: String, visibleExpression: String) {
        val result = Expression(visibleExpression.toExpression()).evaluate().getNumberValue()
        assertEquals(0, BigDecimal(expected).compareTo(result))
    }
}
