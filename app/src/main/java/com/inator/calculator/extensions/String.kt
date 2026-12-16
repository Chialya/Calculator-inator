package com.inator.calculator.extensions

import java.util.Locale
import java.util.regex.Pattern

private val DECIMAL_NUMBER_PATTERN = Pattern.compile("^-?(?:\\d+(?:[.,]\\d*)?|[.,]\\d+)$")

fun String.isValidNumber(): Boolean {
    return DECIMAL_NUMBER_PATTERN.matcher(this).matches()
}

fun String.handleStartingDecimal(): String =
    if (startsWith(".") || startsWith(",")) "0$this" else this

// Komma und Punkt werden bei der Eingabe akzeptiert; intern wird immer ein Punkt verwendet.
fun String.toDecimalValue(): Double? = replace(',', '.').toDoubleOrNull()

// Ergebnisse folgen der Gerätesprache (in Deutschland also mit Dezimalkomma).
fun Double.formatCurrencyAmount(locale: Locale = Locale.getDefault()): String =
    String.format(locale, "%.2f", this)
