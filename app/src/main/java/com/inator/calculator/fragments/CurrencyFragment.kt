package com.inator.calculator.fragments

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.text.method.DigitsKeyListener
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.inator.calculator.R
import com.inator.calculator.adapters.SpinnerAdapter
import com.inator.calculator.databinding.FragmentCurrencyBinding
import com.inator.calculator.extensions.formatCurrencyInput
import com.inator.calculator.extensions.handleStartingDecimal
import com.inator.calculator.extensions.isValidNumber
import com.inator.calculator.viewmodel.CurrencyInputViewModel
import com.inator.calculator.viewmodel.ExchangeRatesViewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.*
import com.google.android.material.snackbar.Snackbar
import com.inator.calculator.util.isLegacyDesign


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
        applyLegacyDesign()

        val sharedPrefs = requireContext().getSharedPreferences("Exchange-Rates", Context.MODE_PRIVATE)
        val savedUpdateTime = sharedPrefs.getLong("_updated_at", 0L)
        // _updated_at wird ausschließlich bei einem erfolgreichen manuellen API-Abruf gesetzt.
        // _date stammt auch aus dem mitgelieferten Offline-Asset und ist kein Abrufzeitpunkt.
        hasExactUpdateTime = savedUpdateTime > 0L
        lastUpdatedAt = savedUpdateTime.takeIf { it > 0L }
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
                updateDefaultCurrencyInput(
                    binding.input1,
                    binding.currencySpinner1.selectedItem as? com.inator.calculator.model.Rate
                )
                updateDefaultCurrencyInput(
                    binding.input2,
                    binding.currencySpinner2.selectedItem as? com.inator.calculator.model.Rate
                )
            }
        }

        setUpViews()
        // Fußzeile nach dem vollständigen View-Aufbau erneut setzen, auch bei Erstinstallation ohne Cache.
        updateRateInfo()
    }

    private fun applyLegacyDesign() {
        if (!isLegacyDesign(requireContext())) return

        val blue = Color.parseColor("#acc7ff")
        val white = Color.parseColor("#fefefe")
        binding.root.setBackgroundColor(Color.parseColor("#1b1b1e"))
        binding.input1.setTextColor(white)
        binding.input2.setTextColor(white)
        listOf(binding.textInputLayout2, binding.textInputLayout).forEach { field ->
            field.setBoxStrokeColorStateList(ColorStateList.valueOf(blue))
            val radius = 16f * resources.displayMetrics.density
            field.setBoxCornerRadii(radius, radius, radius, radius)
        }
        binding.refreshButton.setTextColor(blue)
        binding.rateInfoContainer.children.forEach { child ->
            (child as? android.widget.TextView)?.setTextColor(white)
        }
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

    private fun updateDefaultCurrencyInput(
        editText: com.google.android.material.textfield.TextInputEditText,
        rate: com.inator.calculator.model.Rate?
    ) {
        rate ?: return
        val current = editText.text?.toString().orEmpty()
        val isZero = current.isBlank() ||
            current.replace(',', '.').toBigDecimalOrNull()?.compareTo(java.math.BigDecimal.ZERO) == 0
        if (!isZero) return

        val locale = localeForCurrency(rate.code)
        val symbols = DecimalFormatSymbols.getInstance(locale)
        editText.setText(DecimalFormat("0.00", symbols).format(0.0))
    }

    private fun localeForCurrency(currencyCode: String): Locale {
        val deviceLocale = Locale.getDefault()
        if (runCatching { Currency.getInstance(deviceLocale).currencyCode }.getOrNull() == currencyCode) {
            return deviceLocale
        }
        return Locale.getAvailableLocales()
            .asSequence()
            .filter { it.country.isNotBlank() }
            .filter {
                runCatching { Currency.getInstance(it).currencyCode == currencyCode }
                    .getOrDefault(false)
            }
            .sortedWith(compareBy<Locale>({ it.language != "en" }, { it.country }))
            .firstOrNull() ?: deviceLocale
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
        // Anbieter und Hinweistext stehen statisch im Layout. Hier wird nur das Datum aktualisiert.
        binding.rateInfo.text = dateText
        val isStale = lastUpdatedAt?.let {
            System.currentTimeMillis() - it >= MILLIS_PER_DAY
        } ?: true
        val colorRes = if (isStale) {
            R.color.rate_info_error
        } else {
            R.color.rate_info_normal
        }
        binding.rateInfo.setTextColor(
            ContextCompat.getColor(requireContext(), colorRes)
        )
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
                    val selectedRate = (parent?.adapter as SpinnerAdapter).getItem(position)
                    currencyInputViewModel.setSpinner1(selectedRate)
                    updateDefaultCurrencyInput(binding.input1, selectedRate)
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
                    val selectedRate = (parent?.adapter as SpinnerAdapter).getItem(position)
                    currencyInputViewModel.setSpinner2(selectedRate)
                    updateDefaultCurrencyInput(binding.input2, selectedRate)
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
