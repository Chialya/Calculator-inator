package com.inator.calculator.util

import android.content.Context
import androidx.preference.PreferenceManager
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Anzeigegenauigkeit für Ergebnisfelder (Einstellung "display_precision"). */
enum class DisplayPrecision { SHORT, NORMAL, MAX }

fun displayPrecision(context: Context): DisplayPrecision =
    when (PreferenceManager.getDefaultSharedPreferences(context)
        .getString("display_precision", "normal")) {
        "short" -> DisplayPrecision.SHORT
        "max" -> DisplayPrecision.MAX
        else -> DisplayPrecision.NORMAL
    }

/**
 * Formatierte Zahl. [overline] markiert die periodischen Ziffern im [text]
 * (Ende exklusiv), die mit Überstrich gezeichnet werden.
 */
data class DisplayNumber(val text: String, val overline: IntRange? = null)

object NumberDisplay {
    private const val SHORT_DECIMALS = 2
    private const val SHORT_SCI_DIGITS = 3
    private const val NORMAL_DIGITS = 10
    private const val MAX_DIGITS = 68
    private const val MAX_PERIOD = 20

    /** Reihenfolge: Periode mit Überstrich, sonst Rundung, sonst × 10ⁿ. */
    fun format(value: BigDecimal, precision: DisplayPrecision): DisplayNumber {
        if (value.signum() == 0) return DisplayNumber("0")
        periodic(value, precision)?.let { return it }
        return DisplayNumber(rounded(value, precision))
    }

    private fun rounded(value: BigDecimal, precision: DisplayPrecision): String {
        // Exponent der ersten signifikanten Ziffer (123 -> 2, 0.0012 -> -3).
        val exponent = value.precision() - value.scale() - 1
        return when (precision) {
            DisplayPrecision.SHORT -> {
                val r = value.setScale(SHORT_DECIMALS, RoundingMode.HALF_UP)
                if (r.signum() == 0 || exponent >= NORMAL_DIGITS) {
                    scientific(value, SHORT_SCI_DIGITS)
                } else {
                    plain(r)
                }
            }
            DisplayPrecision.NORMAL ->
                if (exponent >= NORMAL_DIGITS || exponent < -5) scientific(value, NORMAL_DIGITS)
                else plain(value.round(MathContext(NORMAL_DIGITS, RoundingMode.HALF_UP)))
            DisplayPrecision.MAX ->
                if (exponent >= MAX_DIGITS || exponent < -10) scientific(value, MAX_DIGITS)
                else plain(value.round(MathContext(MAX_DIGITS, RoundingMode.HALF_UP)))
        }
    }

    private fun plain(value: BigDecimal): String =
        value.stripTrailingZeros().toPlainString()

    fun scientific(value: BigDecimal, digits: Int): String {
        val r = value.round(MathContext(digits, RoundingMode.HALF_UP)).stripTrailingZeros()
        val exponent = r.precision() - r.scale() - 1
        val mantissa = r.movePointLeft(exponent).stripTrailingZeros().toPlainString()
        return "$mantissa×10${superscript(exponent)}"
    }

    private fun superscript(n: Int): String {
        val digits = "⁰¹²³⁴⁵⁶⁷⁸⁹"
        val s = n.toString().map { if (it == '-') '⁻' else digits[it - '0'] }.joinToString("")
        return s
    }

    /**
     * Erkennt periodische Nachkommastellen in einem Ergebnis, das die volle
     * Rechengenauigkeit ausschöpft (EvalEx: 68 Stellen), z. B. 1/3 oder 1/7.
     */
    private fun periodic(value: BigDecimal, precision: DisplayPrecision): DisplayNumber? {
        val v = value.stripTrailingZeros()
        if (v.precision() < MAX_DIGITS - 2 || v.scale() <= 0) return null
        val negative = v.signum() < 0
        val plainText = v.abs().toPlainString()
        val dot = plainText.indexOf('.')
        if (dot < 0) return null
        val intPart = plainText.substring(0, dot)
        // Letzte Ziffern können gerundet sein und werden ignoriert.
        val fraction = plainText.substring(dot + 1).dropLast(2)
        for (start in 0..minOf(MAX_PERIOD, fraction.length)) {
            for (period in 1..MAX_PERIOD) {
                val tail = fraction.length - start
                if (tail < period * 3) break
                if (isPeriodic(fraction, start, period)) {
                    val prefix = fraction.substring(0, start)
                    val repeat = fraction.substring(start, start + period)
                    if (!fits(intPart, prefix, period * 2, precision)) return null
                    val head = (if (negative) "-" else "") + intPart + "." + prefix
                    val text = head + repeat + repeat
                    return DisplayNumber(text, head.length until text.length)
                }
            }
        }
        return null
    }

    private fun isPeriodic(s: String, start: Int, period: Int): Boolean {
        for (i in start + period until s.length) {
            if (s[i] != s[i - period]) return false
        }
        return true
    }

    private fun fits(intPart: String, prefix: String, repeatLength: Int, precision: DisplayPrecision): Boolean {
        val decimals = prefix.length + repeatLength
        return when (precision) {
            DisplayPrecision.SHORT -> decimals <= SHORT_DECIMALS && intPart.length <= NORMAL_DIGITS
            DisplayPrecision.NORMAL -> significant(intPart, prefix) + repeatLength <= NORMAL_DIGITS
            DisplayPrecision.MAX -> significant(intPart, prefix) + repeatLength <= MAX_DIGITS
        }
    }

    private fun significant(intPart: String, prefix: String): Int =
        if (intPart != "0") intPart.length + prefix.length
        else prefix.trimStart('0').length
}
