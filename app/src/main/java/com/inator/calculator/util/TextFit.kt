package com.inator.calculator.util

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.text.Editable
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextWatcher
import android.text.method.ScrollingMovementMethod
import android.text.style.ReplacementSpan
import android.util.TypedValue
import android.widget.EditText
import android.widget.TextView
import kotlin.math.min
import kotlin.math.roundToInt

/** Zeichnet die Ziffern mit einem Überstrich (Periode). */
class OverlineSpan : ReplacementSpan() {
    private val bounds = Rect()

    override fun getSize(
        paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?
    ): Int {
        if (fm != null) paint.getFontMetricsInt(fm)
        return paint.measureText(text, start, end).roundToInt()
    }

    override fun draw(
        canvas: Canvas, text: CharSequence, start: Int, end: Int,
        x: Float, top: Int, y: Int, bottom: Int, paint: Paint
    ) {
        canvas.drawText(text, start, end, x, y.toFloat(), paint)
        paint.getTextBounds("0", 0, 1, bounds)
        val thickness = paint.textSize * 0.06f
        val lineY = y + bounds.top - thickness * 2
        val oldWidth = paint.strokeWidth
        paint.strokeWidth = thickness
        canvas.drawLine(x, lineY, x + paint.measureText(text, start, end), lineY, paint)
        paint.strokeWidth = oldWidth
    }
}

fun DisplayNumber.toSpanned(): CharSequence {
    val range = overline ?: return text
    return SpannableString(text).apply {
        setSpan(OverlineSpan(), range.first, range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
}

/**
 * Schrift in Stufen: volle Größe für 1 Zeile, sonst genau so klein, dass 2 bzw.
 * 3 Zeilen in die Höhe passen. Kleiner als die 3-Zeilen-Stufe wird es nicht;
 * darüber hinaus wird vertikal gescrollt.
 *
 * [fixedHeight] = Feldhöhe kommt aus dem Layout (Rechner). Sonst ist die Bezugshöhe
 * eine Zeile in voller Schriftgröße (Umrechner-Felder mit wrap_content).
 */
class LineFitter private constructor(
    private val view: TextView,
    private val fixedHeight: Boolean
) {
    private val maxSize = view.textSize
    private val paint = TextPaint(view.paint)

    init {
        view.setHorizontallyScrolling(false)
        view.maxLines = if (fixedHeight) Int.MAX_VALUE else MAX_STEP_LINES
        if (view !is EditText) {
            view.ellipsize = null
            view.movementMethod = ScrollingMovementMethod()
        }
        view.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = fit()
        })
        view.addOnLayoutChangeListener { _, l, t, r, b, ol, ot, or, ob ->
            if (r - l != or - ol || b - t != ob - ot) view.post { fit() }
        }
    }

    fun fit() {
        val width = view.width - view.totalPaddingLeft - view.totalPaddingRight
        if (width <= 0) return
        paint.set(view.paint)
        paint.textSize = maxSize
        val lineRatio = paint.fontSpacing / maxSize
        val height = if (fixedHeight) {
            (view.height - view.totalPaddingTop - view.totalPaddingBottom).toFloat()
        } else {
            maxSize * lineRatio
        }
        if (height <= 0f) return
        var size = maxSize
        for (lines in 1..MAX_STEP_LINES) {
            size = min(maxSize, height / (lines * lineRatio))
            if (lineCount(width, size) <= lines) break
        }
        if (kotlin.math.abs(view.textSize - size) > 0.5f) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, size)
        }
    }

    private fun lineCount(width: Int, size: Float): Int {
        val text = view.text ?: return 1
        if (text.isEmpty()) return 1
        paint.textSize = size
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setIncludePad(view.includeFontPadding)
            .setBreakStrategy(view.breakStrategy)
            .setHyphenationFrequency(view.hyphenationFrequency)
            .build()
            .lineCount
    }

    companion object {
        private const val MAX_STEP_LINES = 3

        fun attach(view: TextView, fixedHeight: Boolean): LineFitter =
            LineFitter(view, fixedHeight).also { view.post { it.fit() } }
    }
}
