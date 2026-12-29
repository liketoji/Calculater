package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.components.CalculatorDisplayCard
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.HistoryPanel
import com.example.ui.components.MemoryBar
import com.example.ui.components.SettingsSheetContent
import com.example.ui.theme.LocalCalculatorPalette
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel
) {
    val context = LocalContext.current
    val palette = LocalCalculatorPalette.current

    var showHistorySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    // Auto-dismiss transient inline feedback pill after 1.8 seconds
    val activeFeedback = state.feedback
    LaunchedEffect(activeFeedback?.id) {
        if (activeFeedback != null) {
            delay(1800)
            viewModel.dismissFeedback(activeFeedback.id)
        }
    }

    val copyResultAction: () -> Unit = {
        val text = viewModel.getCopyableText()
        if (text != null) {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("ClearCalc result", text))
            viewModel.onCopiedToClipboard()
        } else {
            viewModel.onNothingToCopy()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val isWideScreen = maxWidth >= 640.dp
            val isShortHeight = maxHeight < 520.dp
            val decimalSymbol = state.preferences.numberFormat.decimalSeparator.toString()

            if (isWideScreen) {
                // Canonical List/Supporting-Pane Layout for Tablets, Foldables & Landscape
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CalculatorBody(
                        state = state,
                        decimalSymbol = decimalSymbol,
                        showHistoryButton = false,
                        compactHeight = isShortHeight,
                        onHistoryClick = {},
                        onUndoClick = viewModel::onUndo,
                        onCopyClick = copyResultAction,
                        onSettingsClick = { showSettingsSheet = true },
                        onBackspaceClick = viewModel::onBackspace,
                        onClearAll = viewModel::onClearAll,
                        onMemoryAction = viewModel::onMemoryAction,
                        onDigit = viewModel::onDigit,
                        onDecimal = viewModel::onDecimal,
                        onOperator = viewModel::onOperator,
                        onParenthesis = viewModel::onParenthesis,
                        onPercent = viewModel::onPercent,
                        onToggleSign = viewModel::onToggleSign,
                        onEquals = viewModel::onEquals,
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight()
                    )

                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = palette.displaySurface.copy(alpha = 0.72f),
                        border = BorderStroke(palette.displayBorderWidth, palette.displayBorder),
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                    ) {
                        HistoryPanel(
                            items = state.history,
                            numberFormat = state.preferences.numberFormat,
                            precision = state.preferences.decimalPrecision,
                            showCloseButton = false,
                            onClose = {},
                            onSelectResult = viewModel::onReuseHistoryResult,
                            onSelectExpression = viewModel::onReuseHistoryExpression,
                            onClearAll = viewModel::onClearHistory,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            } else {
                // Ergonomic Phone Portrait Layout
                CalculatorBody(
                    state = state,
                    decimalSymbol = decimalSymbol,
                    showHistoryButton = true,
                    compactHeight = isShortHeight,
                    onHistoryClick = { showHistorySheet = true },
                    onUndoClick = viewModel::onUndo,
                    onCopyClick = copyResultAction,
                    onSettingsClick = { showSettingsSheet = true },
                    onBackspaceClick = viewModel::onBackspace,
                    onClearAll = viewModel::onClearAll,
                    onMemoryAction = viewModel::onMemoryAction,
                    onDigit = viewModel::onDigit,
                    onDecimal = viewModel::onDecimal,
                    onOperator = viewModel::onOperator,
                    onParenthesis = viewModel::onParenthesis,
                    onPercent = viewModel::onPercent,
                    onToggleSign = viewModel::onToggleSign,
                    onEquals = viewModel::onEquals,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 540.dp)
                        .align(Alignment.Center)
                )
            }
        }
    }

    if (showHistorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            HistoryPanel(
                items = state.history,
                numberFormat = state.preferences.numberFormat,
                precision = state.preferences.decimalPrecision,
                showCloseButton = true,
                onClose = { showHistorySheet = false },
                onSelectResult = {
                    viewModel.onReuseHistoryResult(it)
                    showHistorySheet = false
                },
                onSelectExpression = {
                    viewModel.onReuseHistoryExpression(it)
                    showHistorySheet = false
                },
                onClearAll = viewModel::onClearHistory,
                modifier = Modifier.fillMaxHeight(0.75f)
            )
        }
    }

    if (showSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            SettingsSheetContent(
                preferences = state.preferences,
                onClose = { showSettingsSheet = false },
                onThemeModeChange = viewModel::setThemeMode,
                onDynamicColorChange = viewModel::setUseDynamicColor,
                onHapticChange = viewModel::setHapticFeedback,
                onLargeKeysChange = viewModel::setLargeKeys,
                onMemoryRowChange = viewModel::setShowMemoryRow,
                onKeepScreenOnChange = viewModel::setKeepScreenOn,
                onNumberFormatChange = viewModel::setNumberFormat,
                onPrecisionChange = viewModel::setDecimalPrecision
            )
        }
    }
}

@Composable
private fun CalculatorBody(
    state: CalculatorUiState,
    decimalSymbol: String,
    showHistoryButton: Boolean,
    compactHeight: Boolean,
    onHistoryClick: () -> Unit,
    onUndoClick: () -> Unit,
    onCopyClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onClearAll: () -> Unit,
    onMemoryAction: (com.example.domain.MemoryAction) -> Unit,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onParenthesis: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 12.dp)
    ) {
        CalculatorDisplayCard(
            state = state,
            showHistoryButton = showHistoryButton,
            onHistoryClick = onHistoryClick,
            onUndoClick = onUndoClick,
            onCopyClick = onCopyClick,
            onSettingsClick = onSettingsClick,
            onBackspaceClick = onBackspaceClick,
            onClearAllLongPress = onClearAll,
            modifier = Modifier.weight(if (compactHeight) 0.34f else 0.35f)
        )

        AnimatedVisibility(
            visible = state.preferences.showMemoryRow,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            MemoryBar(
                hasMemory = state.hasMemory,
                hapticEnabled = state.preferences.hapticFeedback,
                onMemoryAction = onMemoryAction
            )
        }

        CalculatorKeypad(
            decimalSymbol = decimalSymbol,
            largeKeys = state.preferences.largeKeys,
            hapticEnabled = state.preferences.hapticFeedback,
            compactHeight = compactHeight,
            onDigit = onDigit,
            onDecimal = onDecimal,
            onOperator = onOperator,
            onParenthesis = onParenthesis,
            onPercent = onPercent,
            onToggleSign = onToggleSign,
            onClearAll = onClearAll,
            onEquals = onEquals,
            modifier = Modifier.weight(if (compactHeight) 0.66f else 0.65f)
        )

        if (!compactHeight) {
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
