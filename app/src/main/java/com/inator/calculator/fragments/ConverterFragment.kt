package com.inator.calculator.fragments

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ScrollView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.inator.calculator.R
import com.inator.calculator.databinding.FragmentConverterBinding
import com.inator.calculator.extensions.handleStartingDecimal
import com.inator.calculator.extensions.isValidNumber
import com.inator.calculator.viewmodel.ConverterInputViewModel
import com.inator.calculator.util.isLegacyDesign
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputLayout

class ConverterFragment : Fragment(R.layout.fragment_converter) {
    private lateinit var textWatcher1: TextWatcher
    private lateinit var textWatcher2: TextWatcher
    private val converterInputViewModel: ConverterInputViewModel by viewModels()
    private var hasSetSavedSpinners = false

    private var _binding: FragmentConverterBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentConverterBinding.bind(view)
        applyLegacyDesign()
        setUpViews()
    }

    private fun applyLegacyDesign() {
        if (!isLegacyDesign(requireContext())) return

        val blue = Color.parseColor("#acc7ff")
        val white = Color.parseColor("#fefefe")
        binding.root.setBackgroundColor(Color.parseColor("#1b1b1e"))

        val checked = intArrayOf(android.R.attr.state_checked)
        val unchecked = intArrayOf()
        val chipBackground = ColorStateList(arrayOf(checked, unchecked), intArrayOf(blue, Color.TRANSPARENT))
        val chipText = ColorStateList(arrayOf(checked, unchecked), intArrayOf(Color.BLACK, white))
        val chipIcon = ColorStateList(arrayOf(checked, unchecked), intArrayOf(Color.BLACK, white))
        val chipStroke = ColorStateList.valueOf(blue)
        listOf(
            R.id.length, R.id.area, R.id.mass, R.id.speed, R.id.pressure,
            R.id.angle, R.id.data, R.id.volume, R.id.time, R.id.temperature
        ).forEach { id ->
            binding.root.findViewById<Chip>(id)?.apply {
                chipBackgroundColor = chipBackground
                setTextColor(chipText)
                chipIconTint = chipIcon
                chipStrokeColor = chipStroke
                chipStrokeWidth = resources.displayMetrics.density
            }
        }

        binding.editText1.setTextColor(white)
        binding.editText2.setTextColor(white)
        val radius = 16f * resources.displayMetrics.density
        listOf(binding.textInputLayout1, binding.textInputLayout2).forEach { field ->
            field.setBoxStrokeColorStateList(chipStroke)
            field.setBoxCornerRadii(radius, radius, radius, radius)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setUpViews() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds[0]) {
                R.id.length -> {
                    converterInputViewModel.setMeasure("Length")
                }

                R.id.mass -> {
                    converterInputViewModel.setMeasure("Mass")
                }

                R.id.area -> {
                    converterInputViewModel.setMeasure("Area")
                }

                R.id.speed -> {
                    converterInputViewModel.setMeasure("Speed")
                }

                R.id.pressure -> {
                    converterInputViewModel.setMeasure("Pressure")
                }

                R.id.angle -> {
                    converterInputViewModel.setMeasure("Angle")
                }

                R.id.data -> {
                    converterInputViewModel.setMeasure("Data")
                }

                R.id.time -> {
                    converterInputViewModel.setMeasure("Time")
                }

                R.id.volume -> {
                    converterInputViewModel.setMeasure("Volume")
                }

                R.id.temperature -> {
                    converterInputViewModel.setMeasure("Temperature")
                }
            }
            converterInputViewModel.clearSavedSpinners()
        }
        binding.chipGroup.check(converterInputViewModel.getSavedMeasure())
        textWatcher1 = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                s.toString().let {
                    if (it.isValidNumber()) {
                        converterInputViewModel.setInput1(it.handleStartingDecimal())
                    }
                }
            }
        }
        textWatcher2 = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                s.toString().let {
                    if (it.isValidNumber()) {
                        converterInputViewModel.setInput2(it.handleStartingDecimal())
                    }
                }
            }
        }
        // Freier Hintergrund löst den Fokus und schließt die Tastatur – wie beim Währungsrechner.
        val clearInputFocus = {
            binding.editText1.clearFocus()
            binding.editText2.clearFocus()
            (requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                ?.hideSoftInputFromWindow(binding.root.windowToken, 0)
        }
        binding.root.setOnClickListener { clearInputFocus() }
        // Im Hochformat liegt der ScrollView über der unteren freien Fläche und fängt
        // Berührungen selbst ab. Deshalb muss auch er leere Taps weiterreichen.
        binding.root.findViewById<ScrollView>(R.id.converterScrollView)?.apply {
            isClickable = true
            setOnClickListener { clearInputFocus() }
        }

        binding.editText1.addTextChangedListener(textWatcher1)
        binding.editText2.addTextChangedListener(textWatcher2)
        binding.unit1.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                converterInputViewModel.setSpinner1(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}

        }
        binding.unit2.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                converterInputViewModel.setSpinner2(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        converterInputViewModel.getOutputDirect().observe(viewLifecycleOwner) {
            binding.editText2.apply {
                removeTextChangedListener(textWatcher2)
                setText(it)
                addTextChangedListener(textWatcher2)
            }
        }
        converterInputViewModel.getOutputReverse().observe(viewLifecycleOwner) {
            binding.editText1.apply {
                removeTextChangedListener(textWatcher1)
                setText(it)
                addTextChangedListener(textWatcher1)
            }
        }
        converterInputViewModel.getMeasure().observe(
            viewLifecycleOwner
        ) {
            setUpSpinnerAdapter(it)
        }
    }


    private fun setUpSpinnerAdapter(string: String) {

        val unitArray = when (string) {
            "Length" -> R.array.length_units
            "Area" -> R.array.area_units
            "Mass" -> R.array.mass_units
            "Speed" -> R.array.speed_units
            "Pressure" -> R.array.pressure_units
            "Data" -> R.array.storage_units
            "Volume" -> R.array.volume_units
            "Time" -> R.array.time_units
            "Temperature" -> R.array.temperature_units
            "Angle" -> R.array.angle_units
            else -> R.array.length_units
        }
        ArrayAdapter.createFromResource(
            requireContext(),
            unitArray,
            android.R.layout.simple_spinner_item
        ).also { unitAdapter ->
            unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.unit1.adapter = unitAdapter
            binding.unit2.adapter = unitAdapter
            setSavedSpinners()
        }
    }

    private fun setSavedSpinners() {
        if (!hasSetSavedSpinners) {
            binding.unit1.setSelection(converterInputViewModel.getSavedSpinner1())
            binding.unit2.setSelection(converterInputViewModel.getSavedSpinner2())
            hasSetSavedSpinners = true
        } else {
            binding.unit1.setSelection(0)
            binding.unit2.setSelection(1)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}