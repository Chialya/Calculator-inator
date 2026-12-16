package com.inator.calculator.extensions

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.math.RoundingMode
import java.util.Locale
import java.util.regex.Pattern

// Während der Bearbeitung ist genau ein Dezimaltrenner erlaubt.
// Tausendertrennzeichen werden automatisch beim Verlassen des Feldes gesetzt.
private val DECIMAL_NUMBER_PATTERN = Pattern.compile(
    "^-?(?:\\d+(?:[,.]\\d*)?|[,.]\\d+)$"
)

fun String.isValidNumber(): Boolean =
    DECIMAL_NUMBER_PATTERN.matcher(this).matches()

fun String.handleStartingDecimal(): String =
    if (startsWith(".") || startsWith(",")) "0$this" else this

// Die Eingabe wird ohne Gruppierungszeichen verarbeitet; Punkt und Komma
// sind gleichwertige Dezimaltrenner.
fun String.toDecimalValue(): Double? =
    replace(',', '.').toDoubleOrNull()

// Gruppiert die Zahl erst nach der Eingabe entsprechend der Gerätesprache.
fun String.formatCurrencyInput(locale: Locale = Locale.getDefault()): String {
    val normalized = replace(',', '.')
    val value = normalized.toBigDecimalOrNull() ?: return this
    val symbols = DecimalFormatSymbols.getInstance(locale)
    return DecimalFormat("#,##0.00################", symbols).format(value)
}

// Ergebnisse folgen der Gerätesprache und werden auf zwei Stellen gerundet.
fun Double.formatCurrencyAmount(locale: Locale = Locale.getDefault()): String =
    DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(locale)).apply { roundingMode = RoundingMode.HALF_UP }.format(this)
