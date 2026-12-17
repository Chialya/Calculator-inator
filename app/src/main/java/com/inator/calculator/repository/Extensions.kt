package com.inator.calculator.repository

import java.math.BigDecimal

/**
 * Converts a decimal input using the converter's unit-rate convention.
 * Invalid/incomplete inputs and unusable rates are ignored instead of crashing.
 */
fun convertUnitValue(input: String, fromRate: Double, toRate: Double): String? {
    val value = input.replace(',', '.').toDoubleOrNull() ?: return null
    if (!fromRate.isFinite() || fromRate == 0.0 || !toRate.isFinite()) return null
    val result = value * toRate / fromRate
    return result.takeIf { it.isFinite() }?.toString()
}

private val scientificRegex = Regex("×10([⁻⁰¹²³⁴⁵⁶⁷⁸⁹]+)")

/** Wandelt die Anzeige "1.23×10⁻⁴" in einen auswertbaren Ausdruck um. */
private fun String.replaceScientific(): String = replace(scientificRegex) { match ->
    val exponent = match.groupValues[1].map {
        if (it == '⁻') '-' else '0' + "⁰¹²³⁴⁵⁶⁷⁸⁹".indexOf(it)
    }.joinToString("")
    "*10^($exponent)"
}

private val sqrtOperandRegex = Regex("√([0-9]+(?:\\.[0-9]+)?|PI|e)")

/** "√49+1" -> "SQRT(49)+1": die Wurzel gilt nur für die direkt folgende Zahl. */
private fun String.replaceSquareRoots(): String =
    replace("√(", "SQRT(")
        .replace(sqrtOperandRegex) { "SQRT(${it.groupValues[1]})" }
        .replace("√", "SQRT(")

fun String.toExpression(isRadiansMode: Boolean = true): String {
    return replaceScientific()
        .replace('×', '*')
        .replace('÷', '/')
        .replace("π", "PI")
        .replace("sin⁻¹", if (isRadiansMode) "ASINR" else "ASIN")
        .replace("cos⁻¹", if (isRadiansMode) "ACOSR" else "ACOS")
        .replace("tan⁻¹", if (isRadiansMode) "ATANR" else "ATAN")
        .replace("sin(", if (isRadiansMode) "SINR(" else "SIN(")
        .replace("cos(", if (isRadiansMode) "COSR(" else "COS(")
        .replace("tan(", if (isRadiansMode) "TANR(" else "TAN(")
        .replace("ln", "LOG")
        .replace("log", "LOG10")
        .replaceSquareRoots()
        .replace("e", "E")
        .maybeAppendClosedBrackets()
        .replaceFactorials()
}

fun Double.toSimpleString(): String {
    return toBigDecimal().toSimpleString()
}

fun BigDecimal.toSimpleString(): String {
    return toPlainString().removeSuffix(".0")
}

private fun String.replaceFactorials(): String {
    var expression = this
    var index = 0

    while (index < expression.length) {
        if (expression[index] != '!') {
            index++
            continue
        }

        var cursor = index - 1
        while (cursor >= 0 && expression[cursor].isWhitespace()) cursor--
        if (cursor < 0) {
            index++
            continue
        }

        val operandStart = if (expression[cursor] == ')') {
            var depth = 1
            cursor--
            while (cursor >= 0 && depth > 0) {
                when (expression[cursor]) {
                    ')' -> depth++
                    '(' -> depth--
                }
                cursor--
            }
            if (depth != 0) {
                index++
                continue
            }

            val openingParenthesis = cursor + 1
            var functionStart = openingParenthesis
            var nameCursor = openingParenthesis - 1
            while (nameCursor >= 0 &&
                (expression[nameCursor].isLetterOrDigit() || expression[nameCursor] == '_')
            ) {
                nameCursor--
            }
            if (nameCursor < openingParenthesis - 1) nameCursor + 1 else functionStart
        } else {
            while (cursor >= 0 &&
                (expression[cursor].isLetterOrDigit() || expression[cursor] == '.')
            ) {
                cursor--
            }
            cursor + 1
        }

        val operand = expression.substring(operandStart, index).trim()
        if (operand.isEmpty()) {
            index++
            continue
        }

        val prefix = expression.substring(0, operandStart)
        val factorial = "FACT($operand)"
        expression = prefix + factorial + expression.substring(index + 1)
        index = prefix.length + factorial.length
    }

    return expression
}

private fun String.maybeAppendClosedBrackets(): String {
    var expression = this

    var open = 0
    var close = 0

    for (i in indices) {
        if (this[i] == '(') {
            open++
        } else if (this[i] == ')') {
            close++
        }
    }
    if (open - close > 0) {
        repeat(open - close) { expression += ")" }
    } else if (close - open > 0) {
        repeat(close - open) { expression = "($expression" }
    }

    return expression
}
