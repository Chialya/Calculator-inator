package com.inator.calculator.fragments

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.text.method.DigitsKeyListener
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.view.animation.AnimationUtils
import android.widget.AdapterView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.inator.calculator.R
import com.inator.calculator.adapters.SpinnerAdapter
import com.inator.calculator.databinding.FragmentCurrencyBinding
import com.inator.calculator.extensions.formatCurrencyInput
import com.inator.calculator.extensions.handleStartingDecimal
import com.inator.calculator.extensions.isLandscape
import com.inator.calculator.extensions.isValidNumber
import com.inator.calculator.viewmodel.CurrencyInputViewModel
import com.inator.calculator.viewmodel.ExchangeRatesViewModel
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.*
import com.google.android.material.snackbar.Snackbar


class CurrencyFragment : Fragment(R.layout.fragment_currency) {
    private val exchangeRatesViewModel: ExchangeRatesViewModel by viewModels()
    private val currencyInputViewModel: CurrencyInputViewModel by viewModels()

    private var _binding: FragmentCurrencyBinding? = null
    private val binding get() = _binding!!

    // Zeitpunkt des letzten erfolgreichen manuellen Abrufs.
    private var lastUpdatedAt: Long? = null
    private var hasExactUpdateTime: Boolean = false
    private var isFetchingRates: Boolean = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentCurrencyBinding.bind(view)

        val sharedPrefs = requireContext().getSharedPreferences("Exchange-Rates", Context.MODE_PRIVATE)
        val savedUpdateTime = sharedPrefs.getLong("_updated_at", 0L)
        hasExactUpdateTime = savedUpdateTime > 0L
        lastUpdatedAt = savedUpdateTime.takeIf { it > 0L }
            ?: sharedPrefs.getString("_date", null)?.let { date ->
                runCatching {
                    SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
                        isLenient = false
                    }.parse(date)?.time
                }.getOrNull()
            }
        updateRateInfo()

        // Netzwerkabrufe erfolgen ausschließlich nach ausdrücklichem Tippen.
        binding.progressBar.isVisible = false
        exchangeRatesViewModel.isFetching(requireContext()).observe(viewLifecycleOwner) { fetching ->
            isFetchingRates = fetching
            binding.progressBar.isVisible = fetching
            binding.refreshButton.text = getString(
                if (fetching) R.string.rate_updating else R.string.rate_update_action
            )
            binding.refreshButton.isEnabled = !fetching
        }

        exchangeRatesViewModel.getFetchResult().observe(viewLifecycleOwner) { success ->
            if (success == null) return@observe
            if (success) {
                lastUpdatedAt = sharedPrefs.getLong("_updated_at", System.currentTimeMillis())
                hasExactUpdateTime = true
                updateRateInfo()
                Snackbar.make(binding.root, R.string.rate_update_success, Snackbar.LENGTH_LONG).show()
            } else {
                Snackbar.make(binding.root, R.string.rate_update_failed, Snackbar.LENGTH_LONG).show()
            }
        }

        exchangeRatesViewModel.getExchangeRates(requireContext()).observe(
            viewLifecycleOwner
        ) {
            updateRateInfo()
            if (it?.rates != null) {
                binding.currencySpinner1.adapter = SpinnerAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    it.rates
                )
                binding.currencySpinner2.adapter = SpinnerAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    it.rates
                )
                // Gespeicherte Währungen können in neueren Frankfurter-Datensätzen fehlen.
                // In diesem Fall auf EUR/USD zurückfallen, statt Position -1 zu setzen.
                selectSavedCurrency(
                    binding.currencySpinner1,
                    currencyInputViewModel.getSavedSpinner1(),
                    "EUR"
                )
                selectSavedCurrency(
                    binding.currencySpinner2,
                    currencyInputViewModel.getSavedSpinner2(),
                    "USD"
                )
            }
        }

        setUpViews()
    }

    private fun selectSavedCurrency(
        spinner: com.inator.calculator.views.SearchableSpinner,
        savedCode: String?,
        fallbackCode: String
    ) {
        val adapter = spinner.adapter as SpinnerAdapter
        val savedPosition = savedCode?.let { adapter.getPosition(it) } ?: -1
        val fallbackPosition = adapter.getPosition(fallbackCode).takeIf { it >= 0 } ?: 0
        spinner.setSelection(savedPosition.takeIf { it >= 0 } ?: fallbackPosition)
    }

    // Loest ein Theme-Farbattribut sicher auf. "textColorSecondary" & Co. sind meist ein
    // ColorStateList-Selector (TYPE_REFERENCE), kein flacher Farbwert - dann liefert
    // TypedValue.data eine Ressourcen-ID statt eines ARGB-Werts (frueherer Bug: Text unsichtbar,
    // da die Ressourcen-ID direkt als Farbe gesetzt wurde). Bei TYPE_REFERENCE/TYPE_STRING daher
    // ueber ContextCompat.getColorStateList() den tatsaechlichen Default-Farbwert holen.
    private fun resolveThemeColor(attr: Int): Int {
        val typedValue = android.util.TypedValue()
        requireContext().theme.resolveAttribute(attr, typedValue, true)
        return if (typedValue.type == android.util.TypedValue.TYPE_REFERENCE ||
            typedValue.type == android.util.TypedValue.TYPE_STRING
        ) {
            ContextCompat.getColorStateList(requireContext(), typedValue.resourceId)
                ?.defaultColor ?: typedValue.data
        } else {
            typedValue.data
        }
    }

    // Anbieter und letzter erfolgreicher Abruf stehen dauerhaft in der Fußzeile.
    // Älter als 24 Stunden wird ausschließlich optisch rot markiert; es gibt keinen Auto-Abruf.
    private fun updateRateInfo() {
        val dateText = lastUpdatedAt?.let {
            val date = SimpleDateFormat(
                if (hasExactUpdateTime) "dd.MM.yyyy · HH:mm" else "dd.MM.yyyy · ",
                Locale.getDefault()
            ).format(Date(it))
            if (hasExactUpdateTime) date else date + getString(R.string.rate_update_time_unknown)
        } ?: getString(R.string.rate_update_unknown)
        binding.rateInfo.text = getString(R.string.rate_footer, dateText)
        val isStale = lastUpdatedAt?.let {
            System.currentTimeMillis() - it >= MILLIS_PER_DAY
        } ?: false
        val colorAttr = if (isStale) R.attr.rateInfoErrorColor else android.R.attr.textColorSecondary
        binding.rateInfo.setTextColor(resolveThemeColor(colorAttr))
    }


    private fun setUpViews() {
        // numberDecimal allein erlaubt auf Android kein Komma als manuell eingegebenes Zeichen.
        // Der explizite Zeichensatz lässt Punkt und Komma durch die Eingabeprüfung.
        val amountKeyListener = DigitsKeyListener.getInstance("0123456789.,-")
        binding.input1.keyListener = amountKeyListener
        binding.input2.keyListener = amountKeyListener

        // Punkt und Komma werden als lokales Dezimalzeichen interpretiert.
        // Ein zweites Dezimalzeichen wird direkt bei der Eingabe verworfen.
        fun createDecimalInputFilter(): InputFilter {
            val decimalSeparator = DecimalFormatSymbols.getInstance(Locale.getDefault()).decimalSeparator
            val decimalFilter = InputFilter { source, start, end, dest, dstart, dend ->
                val original = source.subSequence(start, end).toString()
                val replacement = original.replace(".", decimalSeparator.toString())
                    .replace(",", decimalSeparator.toString())
                val candidate = dest.substring(0, dstart) + replacement + dest.substring(dend)
                if (candidate.count { it == decimalSeparator } > 1) "" else if (replacement != original) replacement else null
            }
            return decimalFilter
        }
        val decimalFilter1 = createDecimalInputFilter()
        val decimalFilter2 = createDecimalInputFilter()

        // Freier Hintergrund löst den Fokus und schließt die Tastatur.
        binding.root.setOnClickListener {
            binding.input1.clearFocus()
            binding.input2.clearFocus()
            (requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                ?.hideSoftInputFromWindow(binding.root.windowToken, 0)
        }

        binding.change.setOnClickListener {
            binding.run {
                val otherSelected = currencySpinner1.selectedItemPosition
                if (!requireContext().isLandscape) {
                    val moveUpAnimation = AnimationUtils.loadAnimation(context, R.anim.move_up)
                    val moveDownAnimation = AnimationUtils.loadAnimation(context, R.anim.move_down)
                    currencySpinner1.startAnimation(moveDownAnimation)
                    currencySpinner2.startAnimation(moveUpAnimation)
                    currencySpinner1.startAnimation(moveUpAnimation)
                    currencySpinner2.startAnimation(moveDownAnimation)
                }
                currencySpinner1.setSelection(currencySpinner2.selectedItemPosition)
                currencySpinner2.setSelection(otherSelected)
            }
        }
        binding.refreshButton.setOnClickListener {
            if (!isFetchingRates) getExchangeRates()
        }

        binding.currencySpinner1.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    currencyInputViewModel.setSpinner1(
                        (parent?.adapter as SpinnerAdapter).getItem(
                            position
                        )
                    )
                }
            }

        binding.currencySpinner2.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    currencyInputViewModel.setSpinner2(
                        (parent?.adapter as SpinnerAdapter).getItem(
                            position
                        )
                    )
                }
            }

        val textWatcher1 = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                s.toString().let {
                    if (it.isValidNumber()) {
                        currencyInputViewModel.setInput1(it.handleStartingDecimal())
                    }
                }
            }
        }
        val textWatcher2 = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                s.toString().let {
                    if (it.isValidNumber()) {
                        currencyInputViewModel.setInput2(it.handleStartingDecimal())
                    }
                }
            }

        }
        binding.input1.addTextChangedListener(textWatcher1)
        binding.input2.addTextChangedListener(textWatcher2)

        // Tausendertrennzeichen werden nur außerhalb der Bearbeitung angezeigt.
        // Beim Fokussieren entfernen wir sie, damit Punkt oder Komma ausschließlich
        // als ein manuell eingegebener Dezimaltrenner behandelt werden.
        fun configureInputFormatting(
            editText: com.google.android.material.textfield.TextInputEditText,
            watcher: TextWatcher,
            decimalFilter: InputFilter,
            updateValue: (String) -> Unit
        ) {
            editText.setOnFocusChangeListener { _, hasFocus ->
                editText.filters = if (hasFocus) {
                    editText.filters + decimalFilter
                } else {
                    editText.filters.filterNot { it === decimalFilter }.toTypedArray()
                }
                val current = editText.text?.toString().orEmpty()
                val groupingSeparator =
                    java.text.DecimalFormatSymbols.getInstance().groupingSeparator.toString()
                val updated = if (hasFocus) {
                    current.replace(groupingSeparator, "")
                } else {
                    current.formatCurrencyInput()
                }
                if (updated != current) {
                    editText.removeTextChangedListener(watcher)
                    editText.setText(updated)
                    editText.setSelection(updated.length)
                    editText.addTextChangedListener(watcher)
                    if (hasFocus && updated.isValidNumber()) {
                        updateValue(updated.handleStartingDecimal())
                    }
                }
            }
        }
        configureInputFormatting(binding.input1, textWatcher1, decimalFilter1, currencyInputViewModel::setInput1)
        configureInputFormatting(binding.input2, textWatcher2, decimalFilter2, currencyInputViewModel::setInput2)

        currencyInputViewModel.getOutputDirect().observe(
            viewLifecycleOwner
        ) {
            binding.input2.apply {
                removeTextChangedListener(textWatcher2)
                setText(it)
                addTextChangedListener(textWatcher2)
            }
        }
        currencyInputViewModel.getOutputReverse().observe(
            viewLifecycleOwner
        ) {
            binding.input1.apply {
                removeTextChangedListener(textWatcher1)
                setText(it)
                addTextChangedListener(textWatcher1)
            }
        }
    }

    private fun getExchangeRates() {
        exchangeRatesViewModel.fetchExchangeRates(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000L
    }
}
