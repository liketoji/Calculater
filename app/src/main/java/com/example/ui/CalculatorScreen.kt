package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.example.domain.HandednessMode
import com.example.domain.MemoryAction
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

    // Remembered callbacks keep recompositions minimal during rapid button presses
    val onDigit = remember(viewModel) { viewModel::onDigit }
    val onDecimal = remember(viewModel) { viewModel::onDecimal }
    val onOperator = remember(viewModel) { viewModel::onOperator }
    val onParenthesis = remember(viewModel) { viewModel::onParenthesis }
    val onPercent = remember(viewModel) { viewModel::onPercent }
    val onToggleSign = remember(viewModel) { viewModel::onToggleSign }
    val onClearAll = remember(viewModel) { viewModel::onClearAll }
    val onEquals = remember(viewModel) { viewModel::onEquals }
    val onBackspace = remember(viewModel) { viewModel::onBackspace }
    val onUndo = remember(viewModel) { viewModel::onUndo }
    val onMemoryAction = remember(viewModel) { viewModel::onMemoryAction }
    val onHandednessCycle = remember(viewModel) { viewModel::cycleHandednessMode }
    val onOpenHistory = remember { { showHistorySheet = true } }
    val onCloseHistory = remember { { showHistorySheet = false } }
    val onOpenSettings = remember { { showSettingsSheet = true } }
    val onCloseSettings = remember { { showSettingsSheet = false } }

    // Auto-dismiss transient inline feedback pill after 1.8 seconds
    val activeFeedback = state.feedback
    LaunchedEffect(activeFeedback?.id) {
        if (activeFeedback != null) {
            delay(1800)
            viewModel.dismissFeedback(activeFeedback.id)
        }
    }

    val copyResultAction: () -> Unit = remember(context, viewModel) {
        {
            val text = viewModel.getCopyableText()
            if (text != null) {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("ClearCalc result", text))
                viewModel.onCopiedToClipboard()
            } else {
                viewModel.onNothingToCopy()
            }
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
                // Canonical Supporting-Pane Layout for Tablets, Foldables & Landscape
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CalculatorBody(
                        state = state,
                        decimalSymbol = decimalSymbol,
                        showHistoryButton = false,
                        showHandednessToggle = true,
                        compactHeight = isShortHeight,
                        onHistoryClick = onOpenHistory,
                        onUndoClick = onUndo,
                        onCopyClick = copyResultAction,
                        onHandednessCycle = onHandednessCycle,
                        onSettingsClick = onOpenSettings,
                        onBackspaceClick = onBackspace,
                        onClearAll = onClearAll,
                        onMemoryAction = onMemoryAction,
                        onDigit = onDigit,
                        onDecimal = onDecimal,
                        onOperator = onOperator,
                        onParenthesis = onParenthesis,
                        onPercent = onPercent,
                        onToggleSign = onToggleSign,
                        onEquals = onEquals,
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
                            onClose = onCloseHistory,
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
                    showHandednessToggle = true,
                    compactHeight = isShortHeight,
                    onHistoryClick = onOpenHistory,
                    onUndoClick = onUndo,
                    onCopyClick = copyResultAction,
                    onHandednessCycle = onHandednessCycle,
                    onSettingsClick = onOpenSettings,
                    onBackspaceClick = onBackspace,
                    onClearAll = onClearAll,
                    onMemoryAction = onMemoryAction,
                    onDigit = onDigit,
                    onDecimal = onDecimal,
                    onOperator = onOperator,
                    onParenthesis = onParenthesis,
                    onPercent = onPercent,
                    onToggleSign = onToggleSign,
                    onEquals = onEquals,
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
            onDismissRequest = onCloseHistory,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            HistoryPanel(
                items = state.history,
                numberFormat = state.preferences.numberFormat,
                precision = state.preferences.decimalPrecision,
                showCloseButton = true,
                onClose = onCloseHistory,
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
            onDismissRequest = onCloseSettings,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            SettingsSheetContent(
                preferences = state.preferences,
                onClose = onCloseSettings,
                onThemeModeChange = viewModel::setThemeMode,
                onDynamicColorChange = viewModel::setUseDynamicColor,
                onHandednessChange = viewModel::setHandednessMode,
                onHapticChange = viewModel::setHapticFeedback,
                onSoundChange = viewModel::setSoundEffects,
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
    showHandednessToggle: Boolean,
    compactHeight: Boolean,
    onHistoryClick: () -> Unit,
    onUndoClick: () -> Unit,
    onCopyClick: () -> Unit,
    onHandednessCycle: () -> Unit,
    onSettingsClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onClearAll: () -> Unit,
    onMemoryAction: (MemoryAction) -> Unit,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onParenthesis: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = state.preferences
    val handedness = prefs.handednessMode

    // Smoothly narrow and shift keypad toward the chosen thumb edge in one-handed modes
    val keypadWidthFraction by animateFloatAsState(
        targetValue = when (handedness) {
            HandednessMode.CENTERED -> 1f
            HandednessMode.LEFT_HANDED, HandednessMode.RIGHT_HANDED -> 0.84f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "keypad_width_fraction"
    )

    val keypadAlignment = when (handedness) {
        HandednessMode.LEFT_HANDED -> Alignment.CenterStart
        HandednessMode.RIGHT_HANDED -> Alignment.CenterEnd
        HandednessMode.CENTERED -> Alignment.Center
    }

    // Taller display area + lowered keypad so the top row (AC, (), %, ÷) sits easily in thumb reach
    val displayWeight = if (compactHeight) 0.38f else 0.44f
    val keypadWeight = if (compactHeight) 0.62f else 0.56f

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 12.dp)
    ) {
        CalculatorDisplayCard(
            formattedExpression = state.formattedExpression,
            lastSolvedExpression = state.lastSolvedExpression,
            submittedError = state.submittedError,
            justEvaluated = state.justEvaluated,
            canUndo = state.canUndo,
            hasMemory = state.hasMemory,
            hasHistory = state.history.isNotEmpty(),
            largeKeys = prefs.largeKeys,
            hapticEnabled = prefs.hapticFeedback,
            soundEnabled = prefs.soundEffects,
            handednessMode = handedness,
            feedback = state.feedback,
            showHistoryButton = showHistoryButton,
            showHandednessToggle = showHandednessToggle,
            onHistoryClick = onHistoryClick,
            onUndoClick = onUndoClick,
            onCopyClick = onCopyClick,
            onHandednessCycle = onHandednessCycle,
            onSettingsClick = onSettingsClick,
            onBackspaceClick = onBackspaceClick,
            onClearAllLongPress = onClearAll,
            modifier = Modifier.weight(displayWeight)
        )

        Box(
            modifier = Modifier
                .weight(keypadWeight)
                .fillMaxWidth(),
            contentAlignment = keypadAlignment
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(keypadWidthFraction)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 8.dp)
            ) {
                AnimatedVisibility(
                    visible = prefs.showMemoryRow,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    MemoryBar(
                        hasMemory = state.hasMemory,
                        hapticEnabled = prefs.hapticFeedback,
                        soundEnabled = prefs.soundEffects,
                        onMemoryAction = onMemoryAction
                    )
                }

                CalculatorKeypad(
                    decimalSymbol = decimalSymbol,
                    largeKeys = prefs.largeKeys,
                    hapticEnabled = prefs.hapticFeedback,
                    soundEnabled = prefs.soundEffects,
                    compactHeight = compactHeight,
                    onDigit = onDigit,
                    onDecimal = onDecimal,
                    onOperator = onOperator,
                    onParenthesis = onParenthesis,
                    onPercent = onPercent,
                    onToggleSign = onToggleSign,
                    onClearAll = onClearAll,
                    onEquals = onEquals,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (!compactHeight) {
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
