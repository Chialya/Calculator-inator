package com.inator.calculator.fragments

import androidx.core.widget.doAfterTextChanged
import com.inator.calculator.util.toSpanned
import com.inator.calculator.util.displayPrecision
import com.inator.calculator.util.NumberDisplay
import com.inator.calculator.util.LineFitter
import com.inator.calculator.util.DisplayNumber
import android.widget.Toast
import android.content.ClipboardManager
import android.content.ClipData
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.*
import android.view.animation.AnimationUtils
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.addCallback
import androidx.appcompat.R as AppCompatR
import androidx.core.content.getSystemService
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.preference.PreferenceManager
import androidx.slidingpanelayout.widget.SlidingPaneLayout
import com.google.android.material.color.MaterialColors
import com.google.android.material.button.MaterialButton
import com.google.android.material.R as MaterialR
import com.inator.calculator.R
import com.inator.calculator.activities.MainActivity
import com.inator.calculator.databinding.FragmentCalculatorBinding
import com.inator.calculator.extensions.*
import com.inator.calculator.viewmodel.CalculatorInputViewModel
import com.inator.calculator.viewmodel.HistoryViewModel
import com.inator.calculator.views.DraggablePanel


class CalculatorFragment : Fragment() {
    private val historyViewModel: HistoryViewModel by activityViewModels()
    private val calcViewModel: CalculatorInputViewModel by viewModels()

    private val mainActivity get() = activity as MainActivity

    private val historyFragment = HistoryFragment()
    private var inverseMode = false

    private var _binding: Binding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        childFragmentManager.beginTransaction()
            .replace(R.id.historyContainer, historyFragment)
            .commit()
        _binding = Binding(FragmentCalculatorBinding.inflate(layoutInflater, container, false))
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            setUpViews()
            addListeners()
            addObservers()
            setupHistoryPanel()
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, true) {
            when {
                binding.draggablePanel.isOpen() -> {
                    binding.draggablePanel.smoothPanelClose(300)
                }
                binding.slidingPaneLayout.isOpen -> {
                    binding.slidingPaneLayout.closePane()
                }
                else -> {
                    isEnabled = false
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        }
        mainActivity.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {}

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId == android.R.id.home) {
                    binding.draggablePanel.smoothPanelClose(300)
                    return true
                }
                return false
            }
        }, viewLifecycleOwner)
    }

    private val menuProvider = object : MenuProvider {
        override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
            menu.findItem(R.id.delete_history).apply {
                isVisible = true
                setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
            }
            menu.findItem(R.id.action_settings).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        }

        override fun onMenuItemSelected(menuItem: MenuItem) = false
    }

    private fun Binding.setupHistoryPanel() {
        draggablePanel.setPanelSlideListener(object : DraggablePanel.PanelSlideListener {
            override fun onPanelSlide(view: View, mDragOffset: Float) {
                if (input.text.isNullOrEmpty()) {
                    inputField.updateWeight(0f + 0.3f * (1 - mDragOffset))
                    historyContainer.updateWeight(1.0f * mDragOffset)
                } else {
                    inputField.updateWeight(0.3f + 0.3f * (1 - mDragOffset))
                    historyContainer.updateWeight(0.7f * mDragOffset)
                }
            }

            override fun onPanelOpened(view: View) {
                val currentWeight =
                    (inputField.layoutParams as LinearLayout.LayoutParams).weight
                val animator = if (input.text.isNullOrEmpty()) {
                    ValueAnimator.ofFloat(currentWeight, 0.0f)
                } else {
                    header.isVisible = true
                    ValueAnimator.ofFloat(currentWeight, 0.3f)
                }
                animator.addUpdateListener {
                    inputField.updateWeight(it.animatedValue as Float)
                    historyContainer.updateWeight(1.0f - it.animatedValue as Float)
                }
                animator.start()
                mainActivity.apply {
                    setSupportActionBar(historyBar)
                    if (!historyBar.isVisible) {
                        historyBar.show()
                        topAppBar.hide {
                            historyBar.isVisible = true
                            supportActionBar?.setDisplayHomeAsUpEnabled(true)
                        }
                    }
                    disableViewPagerSwipe()

                    // onPanelOpened kann mehrfach kommen (z. B. nach Wischen im Verlauf).
                    // Ohne vorheriges Entfernen würde der Papierkorb-Provider doppelt
                    // registriert und bliebe nach dem Schließen sichtbar.
                    removeMenuProvider(menuProvider)
                    addMenuProvider(menuProvider, viewLifecycleOwner)
                }
            }

            override fun onPanelClosed(view: View) {
                historyFragment.commitPendingRemovals()
                inputField.animateWeight(inputField.weight(), 1.0F)
                historyContainer.animateWeight(historyContainer.weight(), 0.0F)

                header.isVisible = false
                mainActivity.apply {
                    setSupportActionBar(topAppBar)
                    historyBar.hide()
                    topAppBar.show {
                        historyBar.isVisible = false
                        supportActionBar?.setDisplayHomeAsUpEnabled(false)
                    }
                    enableViewPagerSwipe()

                    removeMenuProvider(menuProvider)
                }
            }
        })
    }

    private fun Binding.addObservers() {
        historyViewModel.clickedHistory.observe(viewLifecycleOwner) {
            draggablePanel.smoothPanelClose(300)
            input.setText(it.expr)
            output.text = it.answer.toBigDecimalOrNull()
                ?.let { value -> NumberDisplay.format(value, displayPrecision(requireContext())).toSpanned() }
                ?: it.answer
        }
        calcViewModel.inputLiveData.observe(viewLifecycleOwner) {
            updatingFromViewModel = true
            input.setText(withOverline(it))
            updatingFromViewModel = false
            calcViewModel.calculateOutput()
        }
        calcViewModel.outputLiveData.observe(viewLifecycleOwner) {
            output.text = withOverline(it)
        }
        calcViewModel.cursorLiveData.observe(viewLifecycleOwner) {
            input.setSelection(it.coerceIn(0, input.length()))
        }

        calcViewModel.isInverseLiveData.observe(viewLifecycleOwner) {
            inverseMode = it
            updateInverseButtonStyle()
            if (it) {
                sinButton.setText(R.string.asin)
                cosButton.setText(R.string.acos)
                tanButton.setText(R.string.atan)
                rootButton.setText(R.string.square)
                naturalLogButton.setText(R.string.eRaisedTo)
                log10Button.setText(R.string.tenRaisedTo)
            } else {
                sinButton.setText(R.string.sin)
                cosButton.setText(R.string.cos)
                tanButton.setText(R.string.tan)
                rootButton.setText(R.string.root)
                naturalLogButton.setText(R.string.natural_log)
                log10Button.setText(R.string.log)
            }
        }
    }

    @SuppressLint("RestrictedApi")
    private fun Binding.setUpViews() {

        //Setting AutoResize For TextView
        output.setAutoSizeTextTypeUniformWithConfiguration(
            10,
            24,
            1,
            TypedValue.COMPLEX_UNIT_SP
        )

        // Keep the angle button label in sync with the ViewModel's current mode.
        angleButton.text = resources.getString(
            if (calcViewModel.isRadiansMode) R.string.degree else R.string.radian
        )

        // Apply the persisted calculator palette without changing the app-wide theme.
        // MaterialButton is cast only for its optional icon-tint API.
        applyCalculatorDesign()

        // Don't show keyboard on focus/click
        input.showSoftInputOnFocus = false
        input.requestFocus()
    }

    private fun Binding.addListeners() {
        // Adding OnClick Listener+
        //Handling Numbers
        button0.setOnClickListener {
            calcViewModel.numClicked('0')
        }
        button1.setOnClickListener {
            calcViewModel.numClicked('1')
        }
        button2.setOnClickListener {
            calcViewModel.numClicked('2')
        }
        button3.setOnClickListener {
            calcViewModel.numClicked('3')
        }
        button4.setOnClickListener {
            calcViewModel.numClicked('4')
        }
        button5.setOnClickListener {
            calcViewModel.numClicked('5')
        }
        button6.setOnClickListener {
            calcViewModel.numClicked('6')
        }
        button7.setOnClickListener {
            calcViewModel.numClicked('7')
        }
        button8.setOnClickListener {
            calcViewModel.numClicked('8')
        }
        button9.setOnClickListener {
            calcViewModel.numClicked('9')
        }
        //They are numbers after all
        piButton.setOnClickListener {
            calcViewModel.numClicked('π')
        }
        eulerNumButton.setOnClickListener {
            calcViewModel.numClicked('e')
        }

        //Handling Operations
        addButton.setOnClickListener {
            calcViewModel.operClicked('+')
        }
        subButton.setOnClickListener {
            calcViewModel.operClicked('-')
        }
        multButton.setOnClickListener {
            calcViewModel.operClicked('×')
        }
        divideButton.setOnClickListener {
            calcViewModel.operClicked('÷')
        }
        percentButton.setOnClickListener {
            calcViewModel.operClicked('%')
        }
        powerButton.setOnClickListener {
            calcViewModel.operClicked('^')
        }

        //Handling Decimal
        decimalButton.setOnClickListener {
            calcViewModel.decimalClicked()
        }

        //Handling Functions
        sinButton.setOnClickListener {
            calcViewModel.funClicked((it as Button).text)
        }
        cosButton.setOnClickListener {
            calcViewModel.funClicked((it as Button).text)
        }
        tanButton.setOnClickListener {
            calcViewModel.funClicked((it as Button).text)
        }
        naturalLogButton.setOnClickListener {
            if ((it as Button).text.toString() == "ln") {
                calcViewModel.funClicked(it.text)
            } else {
                calcViewModel.otherClicked(it.text)
            }
        }
        log10Button.setOnClickListener {
            if ((it as Button).text.toString() == "log") {
                calcViewModel.funClicked(it.text)
            } else {
                calcViewModel.otherClicked(it.text)
            }
        }
        rootButton.setOnClickListener {
            calcViewModel.otherClicked((it as Button).text)
        }

        openBracketButton.setOnClickListener {
            calcViewModel.otherClicked('(')
        }
        closeBracketButton.setOnClickListener {
            calcViewModel.otherClicked(')')
        }
        factorialButton.setOnClickListener {
            calcViewModel.otherClicked('!')
        }
        inverseButton.setOnClickListener {
            calcViewModel.inverseClicked()
        }
        angleButton.setOnClickListener {
            calcViewModel.toggleAngleMode()
            angleButton.text = resources.getString(
                if (calcViewModel.isRadiansMode) R.string.degree else R.string.radian
            )
            calcViewModel.calculateOutput()
        }
        equalButton.setOnClickListener {
            calcViewModel.equalClicked(requireContext())
        }
        clearButton.setOnClickListener {
            input.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
            calcViewModel.backspaceClicked(input.text.toString(), input.selectionEnd)
        }

        clearButton.setOnLongClickListener {
            calcViewModel.clearAll()
            return@setOnLongClickListener true
        }

        input.apply {
            setOnClickListener {
                calcViewModel.setCursor(selectionStart)
            }
            setOnLongClickListener {
                calcViewModel.setCursor(selectionStart)
                // Gekürzt angezeigtes Ergebnis: vollen Wert kopieren.
                calcViewModel.exactValueFor(text.toString())?.let { exact ->
                    copyToClipboard(exact)
                    return@setOnLongClickListener true
                }
                return@setOnLongClickListener false
            }
        }
        output.setOnLongClickListener {
            val exact = calcViewModel.lastOutputExact
            if (output.text.isNullOrEmpty() || exact == null) return@setOnLongClickListener false
            copyToClipboard(exact)
            true
        }
        // Direkte Änderungen im Feld (Einfügen, Verlauf) ins ViewModel übernehmen,
        // sonst zeigt dessen Cursor ins Leere (Absturz beim nächsten Tastendruck).
        input.doAfterTextChanged { text ->
            if (!updatingFromViewModel) {
                calcViewModel.syncFromEditor(text?.toString().orEmpty(), input.selectionEnd)
            }
        }
        LineFitter.attach(input, fixedHeight = true)
        LineFitter.attach(output, fixedHeight = true)

        /* Visual Stuff  */
        slidingPaneLayout.addPanelSlideListener(object : SlidingPaneLayout.PanelSlideListener {
            private val move = AnimationUtils.loadAnimation(requireContext(), R.anim.move)
            private val rotateFirst =
                AnimationUtils.loadAnimation(requireContext(), R.anim.rotate_first)

            override fun onPanelSlide(panel: View, slideOffset: Float) {
                slideButton.startAnimation(move)
            }

            override fun onPanelOpened(panel: View) {
                slideButton.clearAnimation()
            }

            override fun onPanelClosed(panel: View) {
                slideButton.clearAnimation()
                slideButton.startAnimation(rotateFirst)
            }
        })

        slideButton.setOnClickListener {
            if (slidingPaneLayout.isOpen) {
                slidingPaneLayout.closePane()
            } else {
                slidingPaneLayout.openPane()
            }
        }

    }

    private fun applyCalculatorDesign() {
        val legacy = PreferenceManager.getDefaultSharedPreferences(requireContext())
            .getString("calculator_design", "legacy") == "legacy"

        if (!legacy) {
            // Material 3 views retain their XML/theme defaults so dynamic colors
            // automatically follow Light/Dark mode and the system color scheme.
            mainActivity.updateCalculatorTabAppearance(false)
            return
        }

        val legacyWhite = Color.parseColor("#fefefe")
        val legacyBlue = Color.parseColor("#acc7ff")
        val legacyBackground = Color.parseColor("#1b1b1e")
        val legacyAdvancedText = Color.parseColor("#17427f")

        binding.root.setBackgroundColor(legacyBackground)
        binding.simpleCalcRoot.setBackgroundColor(Color.parseColor("#44474f"))
        binding.advCalcRoot.backgroundTintList = null
        binding.advCalcRoot.setBackgroundColor(legacyBlue)
        binding.draggablePanel.setBackgroundColor(legacyBackground)
        binding.inputField.setBackgroundColor(legacyBackground)
        binding.input.setTextColor(legacyWhite)
        binding.output.setTextColor(legacyWhite)
        binding.header.setTextColor(legacyWhite)
        binding.dragHandle?.backgroundTintList = ColorStateList.valueOf(legacyBlue)
        mainActivity.updateCalculatorTabAppearance(true)

        val digitButtons = listOf(
            binding.button0, binding.button1, binding.button2, binding.button3,
            binding.button4, binding.button5, binding.button6, binding.button7,
            binding.button8, binding.button9, binding.decimalButton, binding.equalButton
        )
        digitButtons.forEach {
            it.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            it.setTextColor(legacyWhite)
        }

        val operationButtons = listOf(
            binding.addButton, binding.subButton, binding.multButton,
            binding.divideButton, binding.clearButton
        )
        operationButtons.forEach {
            it.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            it.setTextColor(legacyBlue)
        }
        (binding.clearButton as? MaterialButton)?.iconTint = ColorStateList.valueOf(legacyBlue)

        val advancedButtons = listOf(
            binding.angleButton, binding.closeBracketButton, binding.cosButton,
            binding.eulerNumButton, binding.factorialButton, binding.log10Button,
            binding.naturalLogButton, binding.openBracketButton, binding.percentButton,
            binding.piButton, binding.rootButton, binding.powerButton,
            binding.sinButton, binding.tanButton
        )
        advancedButtons.forEach {
            it.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            it.setTextColor(legacyAdvancedText)
        }
        (binding.slideButton as? MaterialButton)?.iconTint =
            ColorStateList.valueOf(legacyAdvancedText)
        updateInverseButtonStyle(
            legacy = true,
            advancedText = legacyAdvancedText,
            onPrimary = legacyAdvancedText,
            primary = legacyBlue
        )
    }

    private fun updateInverseButtonStyle(
        legacy: Boolean = PreferenceManager.getDefaultSharedPreferences(requireContext())
            .getString("calculator_design", "legacy") == "legacy",
        advancedText: Int = Color.parseColor("#17427f"),
        onPrimary: Int = Color.parseColor("#17427f"),
        primary: Int = Color.parseColor("#acc7ff")
    ) {
        if (!legacy) return

        if (inverseMode) {
            binding.inverseButton.backgroundTintList = ColorStateList.valueOf(onPrimary)
            binding.inverseButton.setTextColor(Color.parseColor("#fefefe"))
        } else {
            binding.inverseButton.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            binding.inverseButton.setTextColor(advancedText)
        }
    }

    private var updatingFromViewModel = false

    private fun withOverline(text: String): CharSequence =
        calcViewModel.overlineFor(text)?.let { DisplayNumber(text, it).toSpanned() } ?: text

    private fun copyToClipboard(value: String) {
        val clipboard = requireContext().getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), value))
        Toast.makeText(requireContext(), R.string.result_copied, Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) applyCalculatorDesign()
        val imm: InputMethodManager? = requireContext().getSystemService()
        imm?.hideSoftInputFromWindow(binding.input.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class Binding(binding: FragmentCalculatorBinding) {
        val root = binding.root
        val historyContainer = binding.historyContainer
        val slidingPaneLayout = binding.slidingPaneLayout
        val draggablePanel = binding.draggablePanel
        val simpleCalcRoot = binding.simpleCalc.root
        val advCalcRoot = binding.advCalc.root
        val inputField = binding.inputField.root
        val input = binding.inputField.input
        val header = binding.inputField.header
        val output = binding.inputField.output
        val dragHandle: View? = binding.root.findViewById(R.id.calculatorDragHandle)
        val button0 = binding.simpleCalc.button0
        val button1 = binding.simpleCalc.button1
        val button2 = binding.simpleCalc.button2
        val button3 = binding.simpleCalc.button3
        val button4 = binding.simpleCalc.button4
        val button5 = binding.simpleCalc.button5
        val button6 = binding.simpleCalc.button6
        val button7 = binding.simpleCalc.button7
        val button8 = binding.simpleCalc.button8
        val button9 = binding.simpleCalc.button9
        val addButton = binding.simpleCalc.addButton
        val clearButton = binding.simpleCalc.clearButton
        val decimalButton = binding.simpleCalc.decimalButton
        val divideButton = binding.simpleCalc.divideButton
        val subButton = binding.simpleCalc.subButton
        val multButton = binding.simpleCalc.multButton
        val equalButton = binding.simpleCalc.equalButton
        val angleButton = binding.advCalc.angleButton
        val closeBracketButton = binding.advCalc.closeBracketButton
        val cosButton = binding.advCalc.cosButton
        val eulerNumButton = binding.advCalc.eulerNumButton
        val factorialButton = binding.advCalc.factorialButton
        val inverseButton = binding.advCalc.inverseButton
        val log10Button = binding.advCalc.log10Button
        val naturalLogButton = binding.advCalc.naturalLogButton
        val openBracketButton = binding.advCalc.openBracketButton
        val percentButton = binding.advCalc.percentButton
        val piButton = binding.advCalc.piButton
        val rootButton = binding.advCalc.rootButton
        val powerButton = binding.advCalc.powerButton
        val sinButton = binding.advCalc.sinButton
        val tanButton = binding.advCalc.tanButton
        val slideButton = binding.advCalc.slideButton
    }
}