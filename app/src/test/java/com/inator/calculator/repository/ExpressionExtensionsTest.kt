package com.inator.calculator.repository

import com.ezylang.evalex.Expression
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionExtensionsTest {

    private fun evaluate(input: String, isRadiansMode: Boolean = true): Double =
        Expression(input.toExpression(isRadiansMode)).evaluate().getNumberValue().toDouble()

    @Test
    fun basicOperatorsAndPowerAreEvaluated() {
        assertEquals(6.0, evaluate("2×3"), 0.0000001)
        assertEquals(8.0, evaluate("2^3"), 0.0000001)
    }

    @Test
    fun trigonometricFunctionsRespectAngleMode() {
        assertEquals(0.0, evaluate("sin(π)"), 0.0000001)
        assertEquals(1.0, evaluate("sin(90)", isRadiansMode = false), 0.0000001)
        assertEquals(Math.PI / 2.0, evaluate("sin⁻¹(1)"), 0.0000001)
        assertEquals(90.0, evaluate("sin⁻¹(1)", isRadiansMode = false), 0.0000001)
    }

    @Test
    fun logarithmsUseNaturalAndBaseTenVariants() {
        assertEquals(1.0, evaluate("ln(e)"), 0.0000001)
        assertEquals(2.0, evaluate("log(100)"), 0.0000001)
    }

    @Test
    fun squareRootFactorialAndExponentAreSupported() {
        assertEquals(3.0, evaluate("√9"), 0.0000001)
        assertEquals(120.0, evaluate("5!"), 0.0000001)
    }
}
