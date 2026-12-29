package com.example.ui

import android.app.Application
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import com.example.R
import com.example.data.CalculatorStorage
import com.example.domain.CalcErrorType
import com.example.domain.CalculatorEngine
import com.example.domain.CalculatorPreferences
import com.example.domain.DecimalPrecision
import com.example.domain.EvalResult
import com.example.domain.HandednessMode
import com.example.domain.HistoryItem
import com.example.domain.MemoryAction
import com.example.domain.NumberFormatStyle
import com.example.domain.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal

@Immutable
data class FeedbackToast(
    val id: Long,
    @param:StringRes val messageRes: Int
)

@Immutable
data class CalculatorUiState(
    val expression: String = "",
    val formattedExpression: String = "",
    val lastSolvedExpression: String = "",
    val submittedError: CalcErrorType? = null,
    val justEvaluated: Boolean = false,
    val canUndo: Boolean = false,
    val memoryRawValue: String? = null,
    val history: List<HistoryItem> = emptyList(),
    val preferences: CalculatorPreferences = CalculatorPreferences(),
    val feedback: FeedbackToast? = null
) {
    val hasMemory: Boolean
        get() = memoryRawValue != null &&
            (CalculatorEngine.safeBigDecimal(memoryRawValue)?.compareTo(BigDecimal.ZERO) ?: 0) != 0
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = CalculatorStorage(application)
    private val undoStack = ArrayDeque<String>()
    private var nextHistoryId = System.currentTimeMillis()
    private var nextFeedbackId = 0L

    private val _uiState = MutableStateFlow(
        CalculatorUiState(
            memoryRawValue = storage.loadMemoryValue(),
            history = storage.loadHistory(),
            preferences = storage.loadPreferences()
        )
    )
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onDigit(digit: Char) {
        val current = _uiState.value
        val base = if (current.justEvaluated || current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.appendDigit(base, digit)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false, clearSolvedLine = true)
        }
    }

    fun onDecimal() {
        val current = _uiState.value
        val base = if (current.justEvaluated || current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.appendDecimal(base)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false, clearSolvedLine = true)
        }
    }

    fun onOperator(op: Char) {
        val current = _uiState.value
        val base = if (current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.appendOperator(base, op)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false, clearSolvedLine = true)
        }
    }

    fun onParenthesis() {
        val current = _uiState.value
        val base = if (current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.toggleParenthesis(base)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false, clearSolvedLine = true)
        }
    }

    fun onPercent() {
        val current = _uiState.value
        val base = if (current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.appendPercent(base)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false, clearSolvedLine = true)
        }
    }

    fun onToggleSign() {
        val current = _uiState.value
        val base = if (current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.toggleSign(base)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false, clearSolvedLine = true)
        }
    }

    fun onBackspace() {
        val current = _uiState.value
        if (current.submittedError != null) {
            pushUndo(current.expression)
            updateExpression("", justEvaluated = false, clearSolvedLine = true)
            return
        }
        if (current.expression.isEmpty()) return
        val updated = CalculatorEngine.backspace(current.expression)
        pushUndo(current.expression)
        updateExpression(updated, justEvaluated = false, clearSolvedLine = true)
    }

    fun onClearAll() {
        val current = _uiState.value
        if (current.expression.isNotEmpty() || current.submittedError != null || current.lastSolvedExpression.isNotEmpty()) {
            pushUndo(current.expression)
            updateExpression("", justEvaluated = false, clearSolvedLine = true)
        }
    }

    fun onUndo() {
        if (undoStack.isEmpty()) return
        val previous = undoStack.removeLast()
        updateExpression(previous, justEvaluated = false, clearSolvedLine = true)
    }

    fun onEquals() {
        val current = _uiState.value
        if (current.expression.isBlank()) return
        if (current.justEvaluated && current.submittedError == null) return

        when (val result = CalculatorEngine.evaluate(current.expression)) {
            is EvalResult.Success -> {
                val rawExpr = current.expression
                val rawResult = result.rawString
                val saveToHistory = CalculatorEngine.isMeaningfulCalculation(rawExpr)
                val updatedHistory = if (saveToHistory) {
                    val entry = HistoryItem(
                        id = nextHistoryId++,
                        expression = rawExpr,
                        rawResult = rawResult,
                        timestampMillis = System.currentTimeMillis()
                    )
                    (listOf(entry) + current.history).take(CalculatorStorage.MAX_HISTORY_ITEMS).also {
                        storage.saveHistory(it)
                    }
                } else {
                    current.history
                }

                pushUndo(rawExpr)
                val prefs = current.preferences
                val nextExpr = rawResult.replace('-', CalculatorEngine.MINUS)
                val solvedLine = if (saveToHistory) {
                    "${CalculatorEngine.formatExpression(rawExpr, prefs.numberFormat)} ="
                } else {
                    ""
                }

                _uiState.update {
                    it.copy(
                        expression = nextExpr,
                        formattedExpression = CalculatorEngine.formatResult(
                            result.value,
                            prefs.numberFormat,
                            prefs.decimalPrecision
                        ),
                        lastSolvedExpression = solvedLine,
                        submittedError = null,
                        justEvaluated = true,
                        canUndo = undoStack.isNotEmpty(),
                        history = updatedHistory
                    )
                }
            }
            is EvalResult.Error -> {
                _uiState.update {
                    it.copy(
                        submittedError = result.type,
                        lastSolvedExpression = "",
                        justEvaluated = false
                    )
                }
            }
        }
    }

    fun onMemoryAction(action: MemoryAction) {
        val current = _uiState.value
        when (action) {
            MemoryAction.CLEAR -> {
                storage.saveMemoryValue(null)
                _uiState.update { it.copy(memoryRawValue = null) }
                showFeedback(R.string.memory_cleared)
            }
            MemoryAction.RECALL -> {
                val memRaw = current.memoryRawValue ?: return
                val memCanonical = memRaw.replace('-', CalculatorEngine.MINUS)
                pushUndo(current.expression)
                val nextExpr = if (current.justEvaluated || current.expression.isEmpty() || current.submittedError != null) {
                    memCanonical
                } else {
                    val last = current.expression.last()
                    if (CalculatorEngine.isOperator(last) || last == CalculatorEngine.OPEN_PAREN) {
                        val wrapped = if (memCanonical.startsWith(CalculatorEngine.MINUS)) {
                            "${CalculatorEngine.OPEN_PAREN}$memCanonical${CalculatorEngine.CLOSE_PAREN}"
                        } else memCanonical
                        current.expression + wrapped
                    } else {
                        memCanonical
                    }
                }
                updateExpression(nextExpr, justEvaluated = false, clearSolvedLine = true)
            }
            MemoryAction.ADD, MemoryAction.SUBTRACT -> {
                val targetValue = resolveCurrentNumericValue(current) ?: return
                val existing = current.memoryRawValue?.let { CalculatorEngine.safeBigDecimal(it) } ?: BigDecimal.ZERO
                val updated = if (action == MemoryAction.ADD) {
                    existing.add(targetValue)
                } else {
                    existing.subtract(targetValue)
                }
                val raw = CalculatorEngine.bigDecimalToPlainRaw(updated)
                val toSave = if (updated.compareTo(BigDecimal.ZERO) == 0) null else raw
                storage.saveMemoryValue(toSave)
                _uiState.update { it.copy(memoryRawValue = toSave) }
                showFeedback(R.string.memory_saved)
            }
        }
    }

    fun onReuseHistoryResult(item: HistoryItem) {
        val current = _uiState.value
        pushUndo(current.expression)
        val canonical = item.rawResult.replace('-', CalculatorEngine.MINUS)
        val solvedLine = "${CalculatorEngine.formatExpression(item.expression, current.preferences.numberFormat)} ="
        updateExpression(canonical, justEvaluated = true, clearSolvedLine = false, overrideSolvedLine = solvedLine)
        showFeedback(R.string.history_item_reused)
    }

    fun onReuseHistoryExpression(item: HistoryItem) {
        val current = _uiState.value
        pushUndo(current.expression)
        updateExpression(item.expression, justEvaluated = false, clearSolvedLine = true)
        showFeedback(R.string.history_item_reused)
    }

    fun onClearHistory() {
        storage.saveHistory(emptyList())
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun getCopyableText(): String? {
        val current = _uiState.value
        if (current.submittedError != null) return null
        return current.formattedExpression.takeIf { it.isNotEmpty() }
    }

    fun onCopiedToClipboard() {
        showFeedback(R.string.copied_to_clipboard)
    }

    fun onNothingToCopy() {
        showFeedback(R.string.nothing_to_copy)
    }

    fun dismissFeedback(id: Long) {
        _uiState.update { if (it.feedback?.id == id) it.copy(feedback = null) else it }
    }

    fun cycleHandednessMode() {
        val next = when (_uiState.value.preferences.handednessMode) {
            HandednessMode.CENTERED -> HandednessMode.RIGHT_HANDED
            HandednessMode.RIGHT_HANDED -> HandednessMode.LEFT_HANDED
            HandednessMode.LEFT_HANDED -> HandednessMode.CENTERED
        }
        setHandednessMode(next)
        val toastRes = when (next) {
            HandednessMode.LEFT_HANDED -> R.string.handedness_toast_left
            HandednessMode.CENTERED -> R.string.handedness_toast_centered
            HandednessMode.RIGHT_HANDED -> R.string.handedness_toast_right
        }
        showFeedback(toastRes)
    }

    fun setThemeMode(mode: ThemeMode) = updatePreferences { copy(themeMode = mode) }
    fun setUseDynamicColor(enabled: Boolean) = updatePreferences { copy(useDynamicColor = enabled) }
    fun setHapticFeedback(enabled: Boolean) = updatePreferences { copy(hapticFeedback = enabled) }
    fun setSoundEffects(enabled: Boolean) = updatePreferences { copy(soundEffects = enabled) }
    fun setLargeKeys(enabled: Boolean) = updatePreferences { copy(largeKeys = enabled) }
    fun setShowMemoryRow(enabled: Boolean) = updatePreferences { copy(showMemoryRow = enabled) }
    fun setKeepScreenOn(enabled: Boolean) = updatePreferences { copy(keepScreenOn = enabled) }
    fun setHandednessMode(mode: HandednessMode) = updatePreferences { copy(handednessMode = mode) }
    fun setNumberFormat(style: NumberFormatStyle) = updatePreferences { copy(numberFormat = style) }
    fun setDecimalPrecision(precision: DecimalPrecision) = updatePreferences { copy(decimalPrecision = precision) }

    private fun updatePreferences(transform: CalculatorPreferences.() -> CalculatorPreferences) {
        val newPrefs = _uiState.value.preferences.transform()
        storage.savePreferences(newPrefs)
        _uiState.update { current ->
            val formatted = formatCurrentDisplay(
                expression = current.expression,
                prefs = newPrefs,
                justEvaluated = current.justEvaluated
            )
            current.copy(
                preferences = newPrefs,
                formattedExpression = formatted
            )
        }
    }

    private fun updateExpression(
        expression: String,
        justEvaluated: Boolean,
        clearSolvedLine: Boolean,
        overrideSolvedLine: String? = null
    ) {
        val prefs = _uiState.value.preferences
        val formatted = formatCurrentDisplay(expression, prefs, justEvaluated)
        _uiState.update {
            it.copy(
                expression = expression,
                formattedExpression = formatted,
                lastSolvedExpression = when {
                    overrideSolvedLine != null -> overrideSolvedLine
                    clearSolvedLine -> ""
                    else -> it.lastSolvedExpression
                },
                submittedError = null,
                justEvaluated = justEvaluated,
                canUndo = undoStack.isNotEmpty()
            )
        }
    }

    private fun formatCurrentDisplay(
        expression: String,
        prefs: CalculatorPreferences,
        justEvaluated: Boolean
    ): String {
        if (expression.isEmpty()) return ""
        return if (justEvaluated) {
            val numeric = CalculatorEngine.safeBigDecimal(expression)
            if (numeric != null) {
                CalculatorEngine.formatResult(numeric, prefs.numberFormat, prefs.decimalPrecision)
            } else {
                CalculatorEngine.formatExpression(expression, prefs.numberFormat)
            }
        } else {
            CalculatorEngine.formatExpression(expression, prefs.numberFormat)
        }
    }

    private fun resolveCurrentNumericValue(state: CalculatorUiState): BigDecimal? {
        if (state.expression.isBlank() || state.submittedError != null) return null
        return when (val eval = CalculatorEngine.evaluate(state.expression)) {
            is EvalResult.Success -> eval.value
            is EvalResult.Error -> null
        }
    }

    private fun pushUndo(snapshot: String) {
        if (undoStack.lastOrNull() == snapshot) return
        if (undoStack.size >= MAX_UNDO_STEPS) {
            undoStack.removeFirst()
        }
        undoStack.addLast(snapshot)
    }

    private fun showFeedback(@StringRes messageRes: Int) {
        _uiState.update { it.copy(feedback = FeedbackToast(++nextFeedbackId, messageRes)) }
    }

    companion object {
        private const val MAX_UNDO_STEPS = 40
    }
}
