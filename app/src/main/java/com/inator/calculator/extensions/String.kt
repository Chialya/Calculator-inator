package com.inator.calculator.extensions

import java.util.Locale
import java.util.regex.Pattern

// Deutsches Zahlenformat: optional gruppierte Tausender (1.000,00) oder
// ungegliederte Zahl mit Punkt ODER Komma als Dezimaltrennzeichen.
private val DECIMAL_NUMBER_PATTERN = Pattern.compile(
    "^-?(?:\\d{1,3}(?:\\.\\d{3})+(?:,\\d*)?|\\d+(?:[,.]\\d*)?|[,.]\\d+)$"
)

fun String.isValidNumber(): Boolean {
    return DECIMAL_NUMBER_PATTERN.matcher(this).matches()
}

fun String.handleStartingDecimal(): String =
    if (startsWith(".") || startsWith(",")) "0$this" else this

// Bei deutschem Tausenderformat Gruppierungspunkte entfernen; intern ist der Dezimalpunkt maßgeblich.
fun String.toDecimalValue(): Double? {
    val normalized = if (contains(',')) {
        replace(".", "").replace(',', '.')
    } else {
        this
    }
    return normalized.toDoubleOrNull()
}

// Ergebnisse folgen der Gerätesprache (in Deutschland also mit Dezimalkomma).
fun Double.formatCurrencyAmount(locale: Locale = Locale.getDefault()): String =
    String.format(locale, "%.2f", this)
