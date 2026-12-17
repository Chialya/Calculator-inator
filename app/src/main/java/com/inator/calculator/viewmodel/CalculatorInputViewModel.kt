package com.inator.calculator.viewmodel

import android.app.Application
import android.content.Context
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.inator.calculator.R
import com.inator.calculator.model.History
import com.inator.calculator.repository.AppDatabase
import com.inator.calculator.repository.HistoryRepository
import com.inator.calculator.repository.toExpression
import com.inator.calculator.repository.toSimpleString
import com.ezylang.evalex.Expression
import com.inator.calculator.util.DisplayNumber
import com.inator.calculator.util.NumberDisplay
import com.inator.calculator.util.displayPrecision
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CalculatorInputViewModel(application: Application) : AndroidViewModel(application) {
    private val operators = listOf('^', '÷', '×', '+', '-')
    private val numRegex = "-?[0-9]+\\.?[0-9]*".toRegex()
    private val historyRepository = HistoryRepository(
        AppDatabase.getDatabase(application).getHistoryDao()
    )

    private val inputMutableLiveData = MutableLiveData("")
    val inputLiveData: LiveData<String> = inputMutableLiveData

    private val cursorMutableLiveData = MutableLiveData(0)
    val cursorLiveData: LiveData<Int> = cursorMutableLiveData

    private val outputMutableLiveData = MutableLiveData("")
    val outputLiveData: LiveData<String> = outputMutableLiveData

    private val isInverseMutableLiveData = MutableLiveData(false)
    val isInverseLiveData: LiveData<Boolean> = isInverseMutableLiveData

    private var isDecimal = false

    // Gekürzt angezeigte Ergebnisse: Anzeige-Text -> exakter Wert bzw. Überstrich-Bereich.
    // Rechnet man mit einem angezeigten Ergebnis weiter, wird der exakte Wert verwendet.
    private var lastResult: Pair<String, String>? = null
    private val overlines = mutableMapOf<String, IntRange>()
    var lastOutputExact: String? = null
        private set

    /** Überstrich auch behalten, wenn nach einem Ergebnis weitergetippt wird ("0.33+1"). */
    fun overlineFor(text: String): IntRange? {
        overlines[text]?.let { return it }
        val shown = lastResult?.first ?: return null
        return if (exactExpression(text) != text) overlines[shown] else null
    }

    /** Exakter Wert, falls [text] ein gekürzt angezeigtes Ergebnis ist. */
    fun exactValueFor(text: String): String? =
        lastResult?.takeIf { it.first == text }?.second

    private fun display(value: BigDecimal): DisplayNumber {
        val d = NumberDisplay.format(value, displayPrecision(getApplication<Application>()))
        if (overlines.size > 8) overlines.clear()
        d.overline?.let { overlines[d.text] = it }
        return d
    }

    private fun exactExpression(input: String): String {
        val (shown, exact) = lastResult ?: return input
        if (!input.startsWith(shown)) return input
        val next = input.getOrNull(shown.length)
        if (next != null && (next.isDigit() || next == '.')) return input
        return exact + input.substring(shown.length)
    }

    var isRadiansMode: Boolean = true
        private set

    fun toggleAngleMode() {
        isRadiansMode = !isRadiansMode
    }

    fun setCursor(position: Int) {
        cursorMutableLiveData.value = position.coerceIn(0, (inputLiveData.value ?: "").length)
    }

    /** Cursor immer innerhalb des aktuellen Ausdrucks halten (z. B. nach Einfügen). */
    private fun safeCursor(): Int =
        (cursorLiveData.value ?: 0).coerceIn(0, (inputLiveData.value ?: "").length)

    /**
     * Übernimmt Text, der direkt im Eingabefeld geändert wurde (Einfügen, Verlauf),
     * damit ViewModel und Anzeige nicht auseinanderlaufen.
     */
    fun syncFromEditor(text: String, cursor: Int) {
        val normalized = normalizePasted(text)
        if (normalized != inputLiveData.value) {
            isDecimal = false
            inputMutableLiveData.value = normalized
        }
        cursorMutableLiveData.value =
            (cursor + normalized.length - text.length).coerceIn(0, normalized.length)
    }

    private fun normalizePasted(text: String): String =
        text.filterNot { it.isWhitespace() }
            .replace('*', '×')
            .replace('/', '÷')
            .replace(':', '÷')
            .replace(',', '.')
            .replace('−', '-')
            .replace("sqrt", "√")

    fun numClicked(num: Char) {
        insert(num.toString())
    }

    fun operClicked(oper: Char) {
        insert(oper.toString())
    }

    fun decimalClicked() {
        if (!isDecimal) {
            isDecimal = true
            insert(".")
        }

    }

    fun funClicked(funName: CharSequence) {
        insert("$funName(")
    }

    fun otherClicked(name: CharSequence) {
        insert(name.toString())
    }

    fun otherClicked(name: Char) {
        insert(name.toString())
    }

    fun clearAll() {
        isDecimal = false
        inputMutableLiveData.value = ""
        outputMutableLiveData.value = ""
        cursorMutableLiveData.value = 0
    }

    fun backspaceClicked(expression: String, selectionStart: Int) {
        val oldExpression = inputMutableLiveData.value.orEmpty()
        if (oldExpression.replace(expression, "") == ".") {
            isDecimal = false
        }
        inputMutableLiveData.value = expression
        cursorMutableLiveData.value = selectionStart.coerceIn(0, expression.length)
    }

    fun inverseClicked() {
        isInverseMutableLiveData.value = !isInverseLiveData.value!!
    }

    fun equalClicked(context: Context)  /*if we do have to save to history*/ {
        val currentInput = inputLiveData.value!!
        var result = BigDecimal.ZERO
        try {
            if (currentInput.isNotEmpty() && operators.contains(currentInput.last())) {
                return
            }
            val wasShownResult = lastResult?.first == currentInput
            if (currentInput.isNotEmpty()) {
                result = Expression(exactExpression(currentInput).toExpression(isRadiansMode)).evaluate().getNumberValue()
                val shown = display(result).text
                lastResult = shown to result.toSimpleString()
                inputMutableLiveData.value = shown
            }
            outputMutableLiveData.value = ""
            cursorMutableLiveData.value = inputLiveData.value?.length ?: 0
            if (!currentInput.matches(numRegex) && !wasShownResult) {
                saveToHistory(currentInput, result.toSimpleString())
            }
        } catch (e: Exception) {
            inputMutableLiveData.value = context.getString(R.string.error_text)
        }
    }

    fun calculateOutput() {
        val currentInput = inputLiveData.value!!
        try {
            if (currentInput.matches(numRegex) || currentInput == lastResult?.first) {
                outputMutableLiveData.value = ""
            } else if (currentInput.isNotEmpty()) {
                val result = Expression(exactExpression(currentInput).toExpression(isRadiansMode)).evaluate().getNumberValue()
                lastOutputExact = result.toSimpleString()
                outputMutableLiveData.value = display(result).text
            } else {
                outputMutableLiveData.value = ""
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun saveToHistory(expression: String, answer: String) {
        val calendar = Calendar.getInstance()
        val date = SimpleDateFormat("dd MMM", Locale.getDefault()).format(calendar.time)
        val history = History(expression, answer, date)
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.insert(history)
        }
    }

    private fun insert(input: String) {
        val expression = inputLiveData.value ?: ""
        if (!input.isDigitsOnly() && input != ".") {
            isDecimal = false
        }
        cursorMutableLiveData.value = safeCursor()
        if (cursorLiveData.value == 0) {
            if (!(input == "×" || input == "÷" || input == "^2" || input == "!" || input == "%" || input == "^" || input == ")")) {
                if (expression.isEmpty()) {
                    inputMutableLiveData.value = input
                    cursorMutableLiveData.value = input.length
                } else {
                    add(input)
                }
            }
        } else {
            //We have to validate user input
            val cursorPosition = safeCursor()

            val lastChar = expression[cursorPosition - 1]
            if (input.isDigitsOnly()) {
                add(input)
            } else if (operators.contains(input[0])) {
                if (operators.contains(lastChar)) {
                    if (cursorPosition > 2) {
                        if (operators.contains(expression[cursorPosition - 2]) && lastChar == '-') {
                            return
                        }
                    }
                    if (lastChar == '-' && input == "-") {
                        return
                    }
                    if ((lastChar != '+' && input == "-") && !(lastChar == '-' && input == "+")) {
                        add(input)
                    } else {
                        replace(input)
                    }
                } else {
                    add(input)
                }
            } else {
                add(input)
            }
        }
    }

    private fun add(input: String) {
        val expression = inputLiveData.value.orEmpty()
        val cursorPosition = safeCursor()
        if (cursorPosition == expression.length) {
            inputMutableLiveData.value =
                expression.substring(0, cursorPosition) + input
        } else {
            inputMutableLiveData.value =
                expression.substring(0, cursorPosition) + input + expression.substring(
                    cursorPosition
                )
        }
        cursorMutableLiveData.value = cursorPosition + input.length
    }

    private fun replace(input: String) {
        val expression = inputMutableLiveData.value.orEmpty()
        val cursorPosition = safeCursor()
        if (cursorPosition == 0) return add(input)
        if (cursorPosition == expression.length) {
            inputMutableLiveData.value =
                expression.substring(0, cursorPosition - 1) + input
        } else {
            inputMutableLiveData.value =
                expression.substring(0, cursorPosition - 1) + input + expression.substring(
                    cursorPosition
                )
        }
        cursorMutableLiveData.value = cursorMutableLiveData.value
    }
}