package com.example.ui

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import com.example.R
import com.example.data.CalculatorStorage
import com.example.domain.CalcErrorType
import com.example.domain.CalculatorEngine
import com.example.domain.CalculatorPreferences
import com.example.domain.DecimalPrecision
import com.example.domain.EvalResult
import com.example.domain.HistoryItem
import com.example.domain.MemoryAction
import com.example.domain.NumberFormatStyle
import com.example.domain.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal

data class FeedbackToast(
    val id: Long,
    @param:StringRes val messageRes: Int
)

data class CalculatorUiState(
    val expression: String = "",
    val formattedExpression: String = "",
    val previewResult: String = "",
    val previewError: CalcErrorType? = null,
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
            updateExpression(updated, justEvaluated = false)
        }
    }

    fun onDecimal() {
        val current = _uiState.value
        val base = if (current.justEvaluated || current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.appendDecimal(base)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false)
        }
    }

    fun onOperator(op: Char) {
        val current = _uiState.value
        val base = if (current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.appendOperator(base, op)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false)
        }
    }

    fun onParenthesis() {
        val current = _uiState.value
        val base = if (current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.toggleParenthesis(base)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false)
        }
    }

    fun onPercent() {
        val current = _uiState.value
        val base = if (current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.appendPercent(base)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false)
        }
    }

    fun onToggleSign() {
        val current = _uiState.value
        val base = if (current.submittedError != null) "" else current.expression
        val updated = CalculatorEngine.toggleSign(base)
        if (updated != current.expression) {
            pushUndo(current.expression)
            updateExpression(updated, justEvaluated = false)
        }
    }

    fun onBackspace() {
        val current = _uiState.value
        if (current.submittedError != null) {
            pushUndo(current.expression)
            updateExpression("", justEvaluated = false)
            return
        }
        if (current.expression.isEmpty()) return
        val updated = CalculatorEngine.backspace(current.expression)
        pushUndo(current.expression)
        updateExpression(updated, justEvaluated = false)
    }

    fun onClearAll() {
        val current = _uiState.value
        if (current.expression.isNotEmpty() || current.submittedError != null) {
            pushUndo(current.expression)
            updateExpression("", justEvaluated = false)
        }
    }

    fun onUndo() {
        if (undoStack.isEmpty()) return
        val previous = undoStack.removeLast()
        updateExpression(previous, justEvaluated = false)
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
                // Store canonical expression with display minus sign for smooth continued edits
                val nextExpr = rawResult.replace('-', CalculatorEngine.MINUS)
                _uiState.update {
                    it.copy(
                        expression = nextExpr,
                        formattedExpression = CalculatorEngine.formatResult(
                            result.value,
                            prefs.numberFormat,
                            prefs.decimalPrecision
                        ),
                        previewResult = "",
                        previewError = null,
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
                        previewResult = "",
                        previewError = null,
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
                updateExpression(nextExpr, justEvaluated = false)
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
        updateExpression(canonical, justEvaluated = true)
        showFeedback(R.string.history_item_reused)
    }

    fun onReuseHistoryExpression(item: HistoryItem) {
        val current = _uiState.value
        pushUndo(current.expression)
        updateExpression(item.expression, justEvaluated = false)
        showFeedback(R.string.history_item_reused)
    }

    fun onClearHistory() {
        storage.saveHistory(emptyList())
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun getCopyableText(): String? {
        val current = _uiState.value
        if (current.submittedError != null) return null
        if (current.previewResult.isNotEmpty() && !current.justEvaluated) {
            return current.previewResult
        }
        if (current.formattedExpression.isNotEmpty()) {
            return current.formattedExpression
        }
        return null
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

    fun setThemeMode(mode: ThemeMode) = updatePreferences { copy(themeMode = mode) }
    fun setUseDynamicColor(enabled: Boolean) = updatePreferences { copy(useDynamicColor = enabled) }
    fun setHapticFeedback(enabled: Boolean) = updatePreferences { copy(hapticFeedback = enabled) }
    fun setLargeKeys(enabled: Boolean) = updatePreferences { copy(largeKeys = enabled) }
    fun setShowMemoryRow(enabled: Boolean) = updatePreferences { copy(showMemoryRow = enabled) }
    fun setKeepScreenOn(enabled: Boolean) = updatePreferences { copy(keepScreenOn = enabled) }
    fun setNumberFormat(style: NumberFormatStyle) = updatePreferences { copy(numberFormat = style) }
    fun setDecimalPrecision(precision: DecimalPrecision) = updatePreferences { copy(decimalPrecision = precision) }

    private fun updatePreferences(transform: CalculatorPreferences.() -> CalculatorPreferences) {
        val newPrefs = _uiState.value.preferences.transform()
        storage.savePreferences(newPrefs)
        _uiState.update { current ->
            val recomputed = computeDisplayState(
                expression = current.expression,
                prefs = newPrefs,
                justEvaluated = current.justEvaluated
            )
            current.copy(
                preferences = newPrefs,
                formattedExpression = recomputed.formattedExpr,
                previewResult = recomputed.previewText,
                previewError = recomputed.previewError
            )
        }
    }

    private fun updateExpression(expression: String, justEvaluated: Boolean) {
        val prefs = _uiState.value.preferences
        val display = computeDisplayState(expression, prefs, justEvaluated)
        _uiState.update {
            it.copy(
                expression = expression,
                formattedExpression = display.formattedExpr,
                previewResult = display.previewText,
                previewError = display.previewError,
                submittedError = null,
                justEvaluated = justEvaluated,
                canUndo = undoStack.isNotEmpty()
            )
        }
    }

    private data class DisplayComputation(
        val formattedExpr: String,
        val previewText: String,
        val previewError: CalcErrorType?
    )

    private fun computeDisplayState(
        expression: String,
        prefs: CalculatorPreferences,
        justEvaluated: Boolean
    ): DisplayComputation {
        if (expression.isEmpty()) {
            return DisplayComputation("", "", null)
        }

        if (justEvaluated) {
            val numeric = CalculatorEngine.safeBigDecimal(expression)
            val formatted = if (numeric != null) {
                CalculatorEngine.formatResult(numeric, prefs.numberFormat, prefs.decimalPrecision)
            } else {
                CalculatorEngine.formatExpression(expression, prefs.numberFormat)
            }
            return DisplayComputation(formatted, "", null)
        }

        val formattedExpr = CalculatorEngine.formatExpression(expression, prefs.numberFormat)
        return when (val preview = CalculatorEngine.evaluatePreview(expression)) {
            is EvalResult.Success -> DisplayComputation(
                formattedExpr = formattedExpr,
                previewText = CalculatorEngine.formatResult(
                    preview.value,
                    prefs.numberFormat,
                    prefs.decimalPrecision
                ),
                previewError = null
            )
            is EvalResult.Error -> DisplayComputation(
                formattedExpr = formattedExpr,
                previewText = "",
                previewError = preview.type
            )
            null -> DisplayComputation(formattedExpr, "", null)
        }
    }

    private fun resolveCurrentNumericValue(state: CalculatorUiState): BigDecimal? {
        if (state.expression.isBlank() || state.submittedError != null) return null
        return when (val eval = CalculatorEngine.evaluatePreview(state.expression)
            ?: CalculatorEngine.evaluate(state.expression)) {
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
