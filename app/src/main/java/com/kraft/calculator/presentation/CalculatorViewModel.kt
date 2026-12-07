package com.kraft.calculator.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kraft.calculator.data.HistoryRepository
import com.kraft.calculator.domain.ConverterCategory
import com.kraft.calculator.data.PersistedAppState
import com.kraft.calculator.data.AppStateRepository
import com.kraft.calculator.data.CurrencyRatesRepository
import com.kraft.calculator.data.DataStoreUpdateCacheStore
import com.kraft.calculator.data.UpdateRepository
import com.kraft.calculator.domain.AppUpdateInfo
import com.kraft.calculator.domain.UpdateCheckResult
import com.kraft.calculator.data.RoomHistoryRepository
import com.kraft.calculator.data.SettingsRepository
import com.kraft.calculator.data.AppTheme
import com.kraft.calculator.domain.CalculatorEngine
import com.kraft.calculator.domain.ExpressionTools
import com.kraft.calculator.domain.CalculatorMode
import com.kraft.calculator.domain.CalculatorState
import com.kraft.calculator.domain.AngleMode
import com.kraft.calculator.domain.CalculationEntry
import com.kraft.calculator.domain.SmartFix
import java.math.BigDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        /** Matches `name = expression` assignments. Names: lowercase, 1-12 chars. */
        private val ASSIGNMENT_REGEX = Regex("^([a-z_][a-z0-9_]{0,31})\\s*=\\s*(.+)$")

        /** Engine function/constant names that cannot be used as variables. */
        private val RESERVED_VARIABLE_NAMES = setOf(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "ln", "log", "exp", "abs",
            "sinh", "cosh", "tanh",
            "e", "ans",
        )
    }

    private val historyRepo = RoomHistoryRepository(application)
    private val settingsRepo = SettingsRepository(application)
    private val appStateRepo = AppStateRepository(application)

    @Volatile
    private var currentPrecision: Int = 10
    @Volatile
    private var currentHistorySize: Int = 50

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    private val _state = MutableStateFlow(CalculatorState())

    /** Single write path: keeps cursor inside the expression and clears an error when a
     *  valid result is presented, so state invariants cannot be violated by a caller. */
    private fun updateState(transform: (CalculatorState) -> CalculatorState) {
        _state.update { current ->
            val next = transform(current)
            val cursor = next.cursor.coerceIn(0, next.expression.length)
            val error = if (next.error != null && next.result != "Error") null else next.error
            next.copy(cursor = cursor, error = error)
        }
    }
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    val settings = settingsRepo.settings

    private val _converterCategory = MutableStateFlow(ConverterCategory.LENGTH)
    val converterCategory: StateFlow<ConverterCategory> = _converterCategory.asStateFlow()
    private val _converterInput = MutableStateFlow("1")
    val converterInput: StateFlow<String> = _converterInput.asStateFlow()
    private val _converterFrom = MutableStateFlow(0)
    val converterFrom: StateFlow<Int> = _converterFrom.asStateFlow()
    private val _converterTo = MutableStateFlow(1)
    val converterTo: StateFlow<Int> = _converterTo.asStateFlow()
    private var stateRestored = false

    fun setDefaultMode(mode: String) {
        viewModelScope.launch { settingsRepo.setDefaultMode(mode) }
        updateState { it.copy(mode = runCatching { CalculatorMode.valueOf(mode) }.getOrDefault(CalculatorMode.BASIC)) }
    }

    fun setDefaultAngle(angle: String) {
        viewModelScope.launch { settingsRepo.setDefaultAngle(angle) }
        setAngleMode(runCatching { AngleMode.valueOf(angle) }.getOrDefault(AngleMode.DEGREE))
    }

    var currencyStatus by mutableStateOf("")
        private set

    var updateChecking by mutableStateOf(false)
        private set
    var updateAvailable by mutableStateOf<AppUpdateInfo?>(null)
        private set
    var updateMessage by mutableStateOf("")
        private set

    fun checkForUpdates() {
        updateChecking = true
        updateAvailable = null
        updateMessage = ""
        viewModelScope.launch {
            val result = UpdateRepository(DataStoreUpdateCacheStore(getApplication())).latestRelease()
            updateChecking = false
            when (result) {
                is UpdateCheckResult.Available -> updateAvailable = result.info
                UpdateCheckResult.NoUpdate -> updateMessage = "Up to date"
                UpdateCheckResult.NoAsset -> updateMessage = "Release found, but no APK attached"
                is UpdateCheckResult.Failure -> updateMessage = when (result.kind) {
                    UpdateCheckResult.Failure.Kind.OFFLINE -> "Offline. The app works without this check"
                    UpdateCheckResult.Failure.Kind.RATE_LIMITED -> "GitHub rate limit. Try again later"
                    UpdateCheckResult.Failure.Kind.SERVER -> "GitHub unavailable. Try again later"
                    UpdateCheckResult.Failure.Kind.MALFORMED -> "Unexpected release data"
                }
            }
        }
    }

    fun dismissUpdate() { updateAvailable = null }

    var currencyRates by mutableStateOf<Map<String, Double>>(emptyMap())
        private set

    fun loadCurrencyRates(endpoint: String) {
        viewModelScope.launch {
            currencyRates = CurrencyRatesRepository.rates(endpoint)
        }
    }

    fun refreshCurrencyRates(endpoint: String) {
        viewModelScope.launch {
            val ok = CurrencyRatesRepository.refresh(endpoint)
            currencyRates = CurrencyRatesRepository.rates(endpoint)
            currencyStatus = if (ok) "Rates updated" else "Offline, cached rates kept"
        }
    }

    fun setDecimalSeparator(value: String) { viewModelScope.launch { settingsRepo.setDecimalSeparator(value) } }

    fun setGroupingSeparator(value: String) { viewModelScope.launch { settingsRepo.setGroupingSeparator(value) } }

    fun setMiddleZero(value: Boolean) { viewModelScope.launch { settingsRepo.setMiddleZero(value) } }

    fun setAcButton(value: Boolean) { viewModelScope.launch { settingsRepo.setAcButton(value) } }

    fun setOutputFormat(value: String) { viewModelScope.launch { settingsRepo.setOutputFormat(value) } }

    fun setStartingScreen(value: String) { viewModelScope.launch { settingsRepo.setStartingScreen(value) } }

    fun setKeepScreenOn(value: Boolean) { viewModelScope.launch { settingsRepo.setKeepScreenOn(value) } }

    fun setFractionalOutput(value: Boolean) { viewModelScope.launch { settingsRepo.setFractionalOutput(value) } }

    fun setUnitSorting(value: String) { viewModelScope.launch { settingsRepo.setUnitSorting(value) } }

    fun setFavoritesOnly(value: Boolean) { viewModelScope.launch { settingsRepo.setFavoritesOnly(value) } }

    fun setHiddenCategories(value: String) { viewModelScope.launch { settingsRepo.setHiddenCategories(value) } }

    fun setFavoriteUnits(value: String) { viewModelScope.launch { settingsRepo.setFavoriteUnits(value) } }

    fun setDynamicColor(value: Boolean) { viewModelScope.launch { settingsRepo.setDynamicColor(value) } }

    fun setPartialHistoryView(value: Boolean) { viewModelScope.launch { settingsRepo.setPartialHistoryView(value) } }

    fun setSteppedHistoryView(value: Boolean) { viewModelScope.launch { settingsRepo.setSteppedHistoryView(value) } }

    fun setHistoryViewButton(value: Boolean) { viewModelScope.launch { settingsRepo.setHistoryViewButton(value) } }

    fun setCurrencyApiUrl(value: String) { viewModelScope.launch { settingsRepo.setCurrencyApiUrl(value) } }

    fun setDigitGrouping(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDigitGrouping(enabled) }
    }

    fun resetSettings() {
        viewModelScope.launch { settingsRepo.reset() }
    }

    fun setConverterCategory(value: ConverterCategory) { _converterCategory.value = value }
    fun setConverterInput(value: String) { _converterInput.value = value }
    fun setConverterFrom(value: Int) { _converterFrom.value = value }
    fun setConverterTo(value: Int) { _converterTo.value = value }

    init {
        viewModelScope.launch {
            // The splash is held until this finishes. Never let a corrupt DataStore read
            // strand the user on the splash, always release the gate, even on failure.
            try {
                val saved = appStateRepo.state.first()
                val prefs = settingsRepo.settings.first()
                val fresh = saved.expression.isEmpty() && saved.result == "0"
                updateState {
                    it.copy(
                        expression = saved.expression,
                        displayExpression = saved.expression,
                        result = saved.result,
                        mode = if (fresh) runCatching { CalculatorMode.valueOf(prefs.defaultMode) }
                            .getOrDefault(CalculatorMode.BASIC)
                        else runCatching { CalculatorMode.valueOf(saved.mode) }
                            .getOrDefault(CalculatorMode.BASIC),
                        angleMode = if (fresh) runCatching { AngleMode.valueOf(prefs.defaultAngle) }
                            .getOrDefault(AngleMode.DEGREE)
                        else runCatching { AngleMode.valueOf(saved.angleMode) }
                            .getOrDefault(AngleMode.DEGREE),
                        cursor = saved.expression.length,
                    )
                }
                _converterCategory.value = runCatching { ConverterCategory.valueOf(saved.converterCategory) }
                    .getOrDefault(ConverterCategory.LENGTH)
                _converterInput.value = saved.converterInput
                _converterFrom.value = saved.converterFrom
                _converterTo.value = saved.converterTo
            } finally {
                stateRestored = true
                _ready.value = true
            }
        }
        viewModelScope.launch {
            combine(
                state, _converterCategory, _converterInput, _converterFrom, _converterTo
            ) { s, category, input, from, to ->
                PersistedAppState(
                    expression = s.expression,
                    result = s.result,
                    mode = s.mode.name,
                    angleMode = s.angleMode.name,
                    converterCategory = category.name,
                    converterInput = input,
                    converterFrom = from,
                    converterTo = to,
                )
            }
                .distinctUntilChanged()
                .filter { stateRestored }
                .collect { appStateRepo.save(it) }
        }
        viewModelScope.launch {
            val prefs = settingsRepo.settings.first()
            currentPrecision = prefs.decimalPrecision
            currentHistorySize = prefs.historySize
            val history = if (prefs.historySize == 0) emptyList() else historyRepo.loadHistory(prefs.historySize)
            updateState { it.copy(history = history) }
        }
        // Observe settings for history size + precision changes
        viewModelScope.launch {
            settingsRepo.settings.collect { prefs ->
                currentPrecision = prefs.decimalPrecision
                currentHistorySize = prefs.historySize
                // Trim history if size reduced
                if (prefs.historySize == 0) {
                    updateState { it.copy(history = emptyList()) }
                } else {
                    try {
                        val current = historyRepo.loadHistory(prefs.historySize + 10)
                        if (current.size > prefs.historySize) {
                            // Will trim on next save; force trim via reload
                            updateState { it.copy(history = current.take(prefs.historySize)) }
                        }
                    } catch (_: Exception) { }
                }
            }
        }
    }

    fun setVibration(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setVibration(enabled) }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch { settingsRepo.setTheme(theme) }
    }

    fun setPrecision(precision: Int) {
        viewModelScope.launch { settingsRepo.setPrecision(precision) }
    }

    fun setHistorySize(size: Int) {
        viewModelScope.launch { settingsRepo.setHistorySize(size) }
    }

    // ---------------------------------------------------------------------------
    // Button press dispatch
    // ---------------------------------------------------------------------------
    fun onButtonPressed(key: String) {
        val current = _state.value

        when (key) {
            "=" -> {
                // In ALPHA mode "=" types a literal "=" for variable assignment
                // (e.g. rent=1200); otherwise it evaluates the expression.
                if (current.isAlphaMode) insertAssignmentOperator() else evaluateExpression(current)
            }
            "AC" -> clearAll()
            "C" -> clearEntry()
            "CE" -> clearEntry()
            "BS", "⌫", "DEL" -> backspace()
            "Ans" -> insertText("Ans")
            "÷", "×", "−", "+", "^" -> insertOperator(
                when (key) {
                    "÷" -> "÷"
                    "×" -> "×"
                    "−" -> "−"
                    "+" -> "+"
                    "^" -> "^"
                    else -> key
                }
            )
            "%" -> evaluateModulo(current)
            "²", "³", "⁻¹", "!" -> insertPostfix(key)
            "√" -> insertPrefix("√")
            "∛" -> insertPrefix("∛")
            "(" -> insertText("(")
            ")" -> insertText(")")
            "." -> insertText(".")
            "π", "τ", "e" -> insertConstant(key)
            "→DMS" -> convertToDms(current)
            "→Decimal" -> convertToDecimal(current)
            "→Frac" -> convertToFraction(current)
            "nCr", "nPr" -> insertBinaryIdent(key)
            "x" -> insertText("x")
            "Ran#" -> insertText("Ran#")

            // Scientific functions
            "sin", "cos", "tan", "ln", "log", "abs", "exp" -> insertPrefix(key)
            "asin", "acos", "atan" -> insertPrefix(
                when (key) {
                    "asin" -> "sin⁻¹"
                    "acos" -> "cos⁻¹"
                    "atan" -> "tan⁻¹"
                    else -> key
                }
            )
            "sinh", "cosh", "tanh" -> insertPrefix(key)
            "asinh", "acosh", "atanh" -> insertPrefix(
                when (key) {
                    "asinh" -> "sinh⁻¹"
                    "acosh" -> "cosh⁻¹"
                    "atanh" -> "tanh⁻¹"
                    else -> key
                }
            )
            "10^" -> insertPrefix("10^")
            "e^" -> insertPrefix("e^")

            // Mode toggles
            "MODE" -> toggleMode()
            "DEG" -> setAngleMode(AngleMode.DEGREE)
            "RAD" -> setAngleMode(AngleMode.RADIAN)
            "GRAD" -> setAngleMode(AngleMode.GRAD)
            "DC" -> toggleDcMode()
            "ENG" -> toggleEngMode()

            // Memory
            "MC" -> memoryClear()
            "MR" -> memoryRecall()
            "M+" -> memoryAdd()
            "M−" -> memorySubtract()

            // Toggles
            "ALPHA" -> toggleAlpha()

            // Number keys
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" -> insertDigit(key)
            // Negative prefix
            "(−)", "±" -> insertAtCursor("−")

            // Sci keypad aliases
            "SHIFT", "2nd" -> toggleSecond()
            "S⇔D", "SD" -> toggleSdMode()
            "hyp", "HYP" -> toggleHyp()
            "DRG▶" -> cycleAngleMode()

            // Postfix shorthands (x² means apply ² to current)
            "x²" -> insertPostfix("²")
            "x³" -> insertPostfix("³")
            "x⁻¹" -> insertPostfix("⁻¹")

            // Scientific notation entry
            "×10ˣ", "×10^" -> insertText("×10^(")

            // DMS entry
            "°′″", "°~" -> insertText("°")

            // Fraction shorthands (insert division template)
            "a b/c", "d/c" -> insertText("÷")

            // Memory store/recall (map to M+ / MR for now)
            "STO" -> memoryStore()
            "RCL" -> memoryRecall()


            else -> {
                // Variable name entry: the ALPHA layer sends A-Z; store lowercase.
                if (key.length == 1 && (key[0] in 'A'..'Z' || key[0] in 'a'..'z')) {
                    insertText(key.lowercase())
                }
                /* else ignore */
            }
        }
    }

    // ---------------------------------------------------------------------------
    // Actions
    // ---------------------------------------------------------------------------
    fun loadExpression(expression: String) {
        // History may hold expressions saved before implicit multiplication was handled, so
        // normalise them the same way as pasted text instead of reporting a false syntax error.
        val clean = translatePasted(expression)
        updateState {
            it.copy(
                expression = clean, displayExpression = clean, cursor = clean.length,
                result = if (clean.isEmpty()) "0" else tryEval(clean),
                error = validateExpression(clean), fix = suggestFix(clean), clearOnNextInput = false,
            )
        }
    }

    private fun evaluateExpression(state: CalculatorState) {
        val raw = state.expression.trim()
        if (raw.isEmpty()) return

        // Variable assignment: name = expression (e.g. rent = 1200)
        val assignment = ASSIGNMENT_REGEX.matchEntire(raw)
        if (assignment != null) {
            evaluateAssignment(state, assignment.groupValues[1], assignment.groupValues[2])
            return
        }

        val normalized = CalculatorEngine.normalize(raw)
        if (normalized.isEmpty()) return

        val lastResult = state.lastResult
        try {
            val result = CalculatorEngine.evaluate(
                normalized, state.angleMode, lastResult, state.isEngMode, currentPrecision,
                state.variables,
            )
            val entry = CalculationEntry(
                expression = normalized,
                result = result
            )
            val updatedHistory = if (currentHistorySize == 0) emptyList() else listOf(entry) + state.history

            updateState {
                it.copy(
                    expression = result,
                    displayExpression = normalized,
                    result = result,
                    lastResult = runCatching { BigDecimal(result.replace("−", "-")) }.getOrNull(),
                    lastOperand = null,
                    lastOperator = null,
                    history = updatedHistory,
                    error = null,
                    fix = null,
                    cursor = normalized.length,
                    clearOnNextInput = true,
                )
            }
            saveHistory()
        } catch (e: Exception) {
            updateState {
                it.copy(error = e.message, result = "Error")
            }
        }
    }

    /**
     * Handles `name = expression` assignments (e.g. `rent = 1200`).
     * Evaluates the RHS with currently stored variables, saves the result
     * under [name], and shows `name = value` as confirmation.
     */
    private fun evaluateAssignment(state: CalculatorState, name: String, rhs: String) {
        if (name in RESERVED_VARIABLE_NAMES) {
            updateState { it.copy(error = "$name is reserved", result = "Error") }
            return
        }
        val normalizedRhs = CalculatorEngine.normalize(rhs.trim())
        if (normalizedRhs.isEmpty()) {
            updateState { it.copy(error = "Syntax Error", result = "Error") }
            return
        }
        try {
            val value = CalculatorEngine.evaluate(
                normalizedRhs, state.angleMode, state.lastResult, state.isEngMode,
                currentPrecision, state.variables,
            )
            val numeric = runCatching { BigDecimal(value.replace("−", "-")) }.getOrNull()
            val updatedVariables = state.variables + (name to (numeric ?: BigDecimal.ZERO))
            val entry = CalculationEntry(
                expression = "$name = $normalizedRhs",
                result = value,
            )
            val updatedHistory = listOf(entry) + state.history

            updateState {
                it.copy(
                    expression = "$name = $value",
                    displayExpression = "$name = $value",
                    cursor = "$name = $value".length,
                    error = validateExpression("$name = $value"),
                    fix = suggestFix("$name = $value"),
                    result = value,
                    variables = updatedVariables,
                    lastResult = numeric,
                    lastOperand = null,
                    lastOperator = null,
                    history = updatedHistory,
                    clearOnNextInput = true,
                )
            }
            saveHistory()
        } catch (e: Exception) {
            updateState {
                it.copy(error = e.message, result = "Error")
            }
        }
    }

    /**
     * Inserts a literal "=" for variable assignment (typed via ALPHA + "=")
     * and exits ALPHA mode so digits can follow directly.
     */
    private fun insertAssignmentOperator() {
        val current = _state.value
        val expr = if (current.clearOnNextInput) "" else current.expression
        updateState {
            it.copy(expression = "$expr=", displayExpression = "$expr=", cursor = expr.length + 1, error = validateExpression("$expr="), fix = suggestFix("$expr="), clearOnNextInput = false, isAlphaMode = false)
        }
    }

    private fun clearAll() {
        updateState {
            it.copy(
                expression = "",
                displayExpression = "",
                result = "0",
                cursor = 0,
                error = null,
                fix = null,
                lastOperand = null,
                lastOperator = null,
                clearOnNextInput = false,
            )
        }
    }

    private fun clearEntry() {
        updateState {
            if (it.error != null) {
                it.copy(error = null, displayExpression = "", cursor = 0, fix = null, result = "0", expression = "", clearOnNextInput = false)
            } else {
                it.copy(expression = "", displayExpression = "", result = "0", cursor = 0, fix = null)
            }
        }
    }

    /**
     * Translate an expression copied from outside the app (keyboard, browser, notes) into the
     * notation the engine speaks, then insert it at the caret. Engineering common forms are
     * handled: scientific notation, `**`, `sqrt`, function aliases, bracket styles and implicit
     * multiplication. Anything the engine cannot parse still surfaces as a normal syntax error.
     */
    private fun translatePasted(raw: String): String = ExpressionTools.translate(raw)

    fun replaceExpression(raw: String) {
        val clean = translatePasted(raw)
        val result = if (clean.isEmpty()) "0" else tryEval(clean)
        updateState {
            it.copy(
                expression = clean, displayExpression = clean, cursor = clean.length,
                result = result, error = validateExpression(clean), fix = suggestFix(clean),
                clearOnNextInput = false,
            )
        }
    }

    /** Paste clipboard text at the caret. */
    fun pasteExpression(raw: String) {
        if (raw.isBlank()) return
        val clean = translatePasted(raw)
        if (clean.isEmpty()) return
        insertAtCursor(clean)
    }

    /** Called after the UI has copied the expression to the clipboard. */
    fun cutExpression() {
        updateState {
            it.copy(
                expression = "", displayExpression = "", cursor = 0, result = "0",
                error = null, fix = null,
            )
        }
    }

    fun applyResultAction(action: String) {
        when (action) {
            "PERCENT" -> insertAtCursor("÷100", fromResult = true)
            "EXPONENT" -> insertAtCursor("×10^(", fromResult = true)
        }
    }

    fun setCursor(index: Int) {
        updateState { it.copy(cursor = index.coerceIn(0, it.expression.length)) }
    }

    /** Live syntax check so a broken equation reports itself instead of showing a stale answer. */
    private fun validateExpression(expr: String): String? = ExpressionTools.validate(expr)

    private fun suggestFix(expr: String): SmartFix? = ExpressionTools.suggestFix(expr)

    fun applyFix() {
        val current = _state.value
        val replacement = current.fix?.replacement ?: return
        val result = tryEval(replacement)
        updateState {
            it.copy(
                expression = replacement, displayExpression = replacement, cursor = replacement.length,
                result = result, error = validateExpression(replacement),
                fix = suggestFix(replacement), clearOnNextInput = false,
            )
        }
    }

    /** Insert [text] at the caret. After `=` a fresh digit starts over, an operator chains. */
    private fun insertAtCursor(text: String, fromResult: Boolean = false) {
        val current = _state.value
        val base = when {
            current.clearOnNextInput && fromResult -> current.result
            current.clearOnNextInput -> ""
            else -> current.expression
        }
        val at = current.cursor.coerceIn(0, base.length)
        val newExpr = base.substring(0, at) + text + base.substring(at)
        val newResult = tryEval(newExpr)
        updateState {
            it.copy(
                expression = newExpr,
                displayExpression = newExpr,
                cursor = at + text.length,
                result = newResult,
                error = validateExpression(newExpr),
                fix = suggestFix(newExpr),
                clearOnNextInput = false,
            )
        }
    }

    private fun backspace() {
        val current = _state.value
        if (current.clearOnNextInput) {
            val base = current.result
            if (base.isEmpty()) return
            val at = base.length
            val newExpr = base.substring(0, at - 1)
            val newResult = if (newExpr.isEmpty()) "0" else tryEval(newExpr)
            updateState {
                it.copy(
                    expression = newExpr, displayExpression = newExpr, cursor = at - 1,
                    result = newResult, clearOnNextInput = false, error = null, fix = null,
                )
            }
            return
        }
        if (current.expression.isEmpty()) return

        val at = current.cursor.coerceIn(1, current.expression.length)
        val newExpr = current.expression.removeRange(at - 1, at)
        val newResult = if (newExpr.isEmpty()) "0" else tryEval(newExpr)
        updateState {
            it.copy(
                expression = newExpr, displayExpression = newExpr, cursor = at - 1,
                result = newResult, error = validateExpression(newExpr),
                fix = suggestFix(newExpr),
            )
        }
    }

    private fun insertDigit(digit: String) {
        val current = _state.value
        val base = if (current.clearOnNextInput) "" else current.expression
        val at = current.cursor.coerceIn(0, base.length)
        if (base.getOrNull(at - 1)?.let { it == ')' || it.isLetter() } == true) insertAtCursor("×$digit")
        else insertAtCursor(digit)
    }

    private fun insertOperator(op: String) = insertAtCursor(op, fromResult = true)

    private fun insertPrefix(op: String) = insertAtCursor("$op(")

    private fun insertPostfix(op: String) = insertAtCursor(op, fromResult = true)

    private fun insertText(text: String) {
        val current = _state.value
        val base = if (current.clearOnNextInput) "" else current.expression
        val at = current.cursor.coerceIn(0, base.length)
        val prev = base.getOrNull(at - 1)
        // 9(7+9) is written as 9×(7+9), the way a scientific calculator reads it.
        if (text == "(" && prev != null && (prev.isDigit() || prev == ')' || prev == '.')) {
            insertAtCursor("×(")
        } else {
            insertAtCursor(text)
        }
    }

    private fun insertConstant(text: String) {
        val current = _state.value
        val base = if (current.clearOnNextInput) "" else current.expression
        val at = current.cursor.coerceIn(0, base.length)
        if (base.getOrNull(at - 1)?.let { it == ')' || it.isLetter() } == true) insertAtCursor("×$text")
        else insertAtCursor(text)
    }

    private fun insertBinaryIdent(op: String) = insertAtCursor(op, fromResult = true)

    private fun evaluateModulo(state: CalculatorState) {
        val expr = state.expression.trim()
        if (expr.isEmpty()) return
        try {
            // Find last number in expression
            val numRegex = Regex("""(\d+\.?\d*)\s*$""")
            val match = numRegex.find(expr) ?: return
            val lastNum = runCatching { BigDecimal(match.groupValues[1]) }.getOrDefault(BigDecimal.ZERO)
            val prefix = expr.substring(0, match.range.first).trim()

            val newExpr = if (prefix.isEmpty()) {
                // Just a number: X% -> X/100
                "(${match.groupValues[1]}÷100)"
            } else {
                val lastOp = prefix.lastOrNull()
                val baseExpr = prefix.dropLast(1).trim()
                if ((lastOp == '+' || lastOp == '−') && baseExpr.isNotEmpty()) {
                    // A+B% -> A+A*B/100, A-B% -> A-A*B/100
                    try {
                        val base = CalculatorEngine.evaluate(
                            CalculatorEngine.normalize(baseExpr),
                            state.angleMode, state.lastResult, state.isEngMode,
                            currentPrecision, state.variables,
                        )
                        "($baseExpr$lastOp$base×${match.groupValues[1]}÷100)"
                    } catch (_: Exception) {
                        "($prefix${match.groupValues[1]}÷100)"
                    }
                } else if (lastOp == ')') {
                    // (A+B)% -> (A+B)×(B/100)
                    "($prefix×(${match.groupValues[1]}÷100))"
                } else {
                    // A×B% or A÷B% -> A×(B/100)
                    "($prefix(${match.groupValues[1]}÷100))"
                }
            }
            updateState { it.copy(expression = newExpr, displayExpression = newExpr, error = validateExpression(newExpr), fix = suggestFix(newExpr), cursor = newExpr.length) }
        } catch (_: Exception) { }
    }

    private fun convertToDms(state: CalculatorState) {
        val value = state.result.replace("−", "-").toDoubleOrNull() ?: return
        if (kotlin.math.abs(value) > 1_000_000) return
        val degrees = value.toInt()
        val minutesRem = (value - degrees) * 60
        val minutes = minutesRem.toInt().coerceIn(0, 59)
        val seconds = ((minutesRem - minutes) * 60).coerceIn(0.0, 59.9)
        updateState { it.copy(result = "$degrees°${minutes}′${String.format(java.util.Locale.US, "%.1f", seconds)}″") }
    }

    private fun convertToDecimal(state: CalculatorState) {
        val value = state.result.replace("−", "-").toDoubleOrNull() ?: return
        updateState { it.copy(result = value.toString()) }
    }

    private fun convertToFraction(state: CalculatorState) {
        val value = state.result.replace("−", "-").toDoubleOrNull() ?: return
        val frac = CalculatorEngine.formatAsFraction(value, mixedFraction = true)
        if (frac != null) {
            updateState { it.copy(result = frac) }
        }
    }

    // Mode toggles
    private fun toggleMode() {
        updateState {
            it.copy(mode = if (it.mode == CalculatorMode.BASIC) CalculatorMode.SCIENTIFIC else CalculatorMode.BASIC)
        }
    }

    private fun setAngleMode(mode: AngleMode) {
        updateState { it.copy(angleMode = mode) }
        val current = _state.value
        if (current.expression.isNotEmpty()) {
            updateState { it.copy(result = tryEval(current.expression)) }
        }
    }

    private fun cycleAngleMode() {
        val next = when (_state.value.angleMode) {
            AngleMode.DEGREE -> AngleMode.RADIAN
            AngleMode.RADIAN -> AngleMode.GRAD
            AngleMode.GRAD -> AngleMode.DEGREE
        }
        setAngleMode(next)
    }

    private fun toggleSdMode() {
        updateState { it.copy(isSDMode = !it.isSDMode) }
    }

    private fun toggleDcMode() {
        updateState { it.copy(isDCMode = !it.isDCMode) }
    }

    private fun toggleEngMode() {
        updateState { it.copy(isEngMode = !it.isEngMode) }
    }

    private fun toggleAlpha() {
        updateState { it.copy(isAlphaMode = !it.isAlphaMode) }
    }

    private fun toggleHyp() {
        updateState { it.copy(isHypMode = !it.isHypMode) }
    }

    private fun toggleSecond() {
        updateState { it.copy(isSecondMode = !it.isSecondMode) }
    }

    // Memory
    private fun memoryClear() {
        updateState { it.copy(memory = BigDecimal.ZERO) }
    }

    private fun memoryStore() {
        val value = runCatching { BigDecimal(_state.value.result.replace("−", "-")) }.getOrNull() ?: return
        updateState { it.copy(memory = value) }
    }

    private fun memoryRecall() {
        updateState {
            val memStr = formatMemory(it.memory)
            it.copy(expression = memStr, displayExpression = memStr, result = memStr, cursor = memStr.length, error = validateExpression(memStr), fix = suggestFix(memStr), clearOnNextInput = false)
        }
    }

    private fun memoryAdd() {
        val current = _state.value
        val value = runCatching { BigDecimal(current.result.replace("−", "-")) }.getOrNull() ?: return
        updateState { it.copy(memory = it.memory.add(value)) }
    }

    private fun memorySubtract() {
        val current = _state.value
        val value = runCatching { BigDecimal(current.result.replace("−", "-")) }.getOrNull() ?: return
        updateState { it.copy(memory = it.memory.subtract(value)) }
    }

    private fun formatMemory(value: BigDecimal): String {
        if (value.stripTrailingZeros().scale() <= 0) return value.toBigInteger().toString()
        return CalculatorEngine.normalize(value.toPlainString())
    }

    // History (Room-backed with stable IDs)
    private fun saveHistory() {
        viewModelScope.launch {
            try {
                val latest = _state.value.history.firstOrNull() ?: return@launch
                historyRepo.saveEntry(latest.expression, latest.result, currentHistorySize)
            } catch (_: Exception) { }
        }
    }

    fun deleteHistoryEntry(timestamp: Long) {
        val entry = _state.value.history.firstOrNull { it.timestamp == timestamp }
        updateState {
            it.copy(history = it.history.filter { e -> e.timestamp != timestamp })
        }
        viewModelScope.launch {
            try {
                if (entry != null) {
                    historyRepo.deleteByExpression(entry.expression, entry.timestamp)
                }
            } catch (_: Exception) { }
        }
    }

    fun clearHistory() {
        updateState { it.copy(history = emptyList()) }
        viewModelScope.launch {
            try {
                historyRepo.clearAll()
            } catch (_: Exception) { }
        }
    }

    // Utility
    private fun tryEval(expr: String): String {
        if (expr.isEmpty()) return "0"
        if ('=' in expr) return _state.value.result // no live preview for assignments
        val normalized = CalculatorEngine.normalize(expr)
        return try {
            CalculatorEngine.evaluate(
                normalized, _state.value.angleMode, _state.value.lastResult,
                _state.value.isEngMode, currentPrecision, _state.value.variables,
            )
        } catch (_: Exception) { _state.value.result }
    }
}
