package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CalculatorEngine
import com.example.domain.DecimalPrecision
import com.example.domain.HistoryItem
import com.example.domain.NumberFormatStyle
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.SpaceGroteskFontFamily
import java.util.Calendar

@Composable
fun HistoryPanel(
    items: List<HistoryItem>,
    numberFormat: NumberFormatStyle,
    precision: DecimalPrecision,
    showCloseButton: Boolean,
    onClose: () -> Unit,
    onSelectResult: (HistoryItem) -> Unit,
    onSelectExpression: (HistoryItem) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorPalette.current
    var showConfirmClear by remember { mutableStateOf(false) }

    val startOfToday = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val (todayItems, earlierItems) = remember(items, startOfToday) {
        items.partition { it.timestampMillis >= startOfToday }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (items.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.history_count_format, items.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedInk
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (items.isNotEmpty()) {
                    val clearCd = stringResource(R.string.cd_clear_history)
                    TextButton(
                        onClick = { showConfirmClear = true },
                        modifier = Modifier
                            .semantics { contentDescription = clearCd }
                            .testTag("history_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = palette.clearInk
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = stringResource(R.string.history_clear),
                            color = palette.clearInk
                        )
                    }
                }
                if (showCloseButton) {
                    val closeCd = stringResource(R.string.cd_close)
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .semantics { contentDescription = closeCd }
                            .testTag("history_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = palette.displaySurface,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Calculate,
                                contentDescription = null,
                                tint = palette.operatorInk,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.history_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.history_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedInk,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (todayItems.isNotEmpty()) {
                    item(key = "header_today") {
                        SectionLabel(text = stringResource(R.string.today_label))
                    }
                    items(todayItems, key = { it.id }) { item ->
                        HistoryRowCard(
                            item = item,
                            numberFormat = numberFormat,
                            precision = precision,
                            onClick = { onSelectResult(item) },
                            onLongClick = { onSelectExpression(item) }
                        )
                    }
                }
                if (earlierItems.isNotEmpty()) {
                    item(key = "header_earlier") {
                        Spacer(modifier = Modifier.height(4.dp))
                        SectionLabel(text = stringResource(R.string.earlier_label))
                    }
                    items(earlierItems, key = { it.id }) { item ->
                        HistoryRowCard(
                            item = item,
                            numberFormat = numberFormat,
                            precision = precision,
                            onClick = { onSelectResult(item) },
                            onLongClick = { onSelectExpression(item) }
                        )
                    }
                }
                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            title = { Text(text = stringResource(R.string.history_clear_confirm_title)) },
            text = { Text(text = stringResource(R.string.history_clear_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmClear = false
                        onClearAll()
                    },
                    modifier = Modifier.testTag("history_confirm_clear_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_clear_all),
                        color = palette.errorInk
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = LocalCalculatorPalette.current.mutedInk,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryRowCard(
    item: HistoryItem,
    numberFormat: NumberFormatStyle,
    precision: DecimalPrecision,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalCalculatorPalette.current
    val formattedExpr = remember(item.expression, numberFormat) {
        CalculatorEngine.formatExpression(item.expression, numberFormat)
    }
    val formattedResult = remember(item.rawResult, numberFormat, precision) {
        val dec = CalculatorEngine.safeBigDecimal(item.rawResult)
        if (dec != null) {
            CalculatorEngine.formatResult(dec, numberFormat, precision)
        } else {
            item.rawResult
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.digitBg,
        border = BorderStroke(palette.keyBorderWidth, palette.keyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                indication = ripple(bounded = true),
                interactionSource = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("history_item_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = formattedExpr,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 15.sp,
                color = palette.mutedInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum"
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "= $formattedResult",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}
