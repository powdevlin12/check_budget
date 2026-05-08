package com.dttrn.moneyflow.presentation.screen.addtransaction

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dttrn.moneyflow.domain.model.BudgetFund
import com.dttrn.moneyflow.domain.model.Category
import com.dttrn.moneyflow.domain.model.TransactionType
import com.dttrn.moneyflow.domain.model.Wallet
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    onDismiss: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Success → dismiss after short delay
    LaunchedEffect(uiState.saveComplete) {
        if (uiState.saveComplete) {
            kotlinx.coroutines.delay(600)
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        // Success overlay
        AnimatedVisibility(
            visible = uiState.saveComplete,
            enter = scaleIn(tween(300)) + fadeIn(tween(300)),
            exit = scaleOut() + fadeOut()
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Đã ghi!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!uiState.saveComplete) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp)
            ) {
                // ── Header ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Ghi giao dịch",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Đóng")
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── Transaction type tabs ──
                TransactionTypeSelector(
                    selected = uiState.selectedType,
                    onSelect = { viewModel.selectType(it) }
                )

                Spacer(Modifier.height(20.dp))

                // ── Amount display ──
                AmountDisplay(
                    amountText = uiState.amountText,
                    type = uiState.selectedType
                )

                Spacer(Modifier.height(16.dp))

                // ── Note field ──
                OutlinedTextField(
                    value = uiState.note,
                    onValueChange = { viewModel.updateNote(it) },
                    label = { Text("Ghi chú (gợi ý category tự động)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )

                // ── Category suggestion banner ──
                AnimatedVisibility(visible = uiState.suggestedCategory != null) {
                    uiState.suggestedCategory?.let { suggested ->
                        SuggestionBanner(
                            category = suggested,
                            onAccept = { viewModel.acceptSuggestion() },
                            onDismiss = { viewModel.updateNote(uiState.note) }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── Category grid ──
                if (uiState.selectedType != TransactionType.TRANSFER) {
                    CategoryGrid(
                        categories = uiState.categories.filter { cat ->
                            when (uiState.selectedType) {
                                TransactionType.EXPENSE -> cat.type.name != "INCOME"
                                TransactionType.INCOME -> cat.type.name != "EXPENSE"
                                else -> true
                            }
                        },
                        selected = uiState.selectedCategory,
                        onSelect = { viewModel.selectCategory(it) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                // ── Fund / Wallet selector ──
                if (uiState.selectedType == TransactionType.EXPENSE && uiState.funds.isNotEmpty()) {
                    FundSelector(
                        funds = uiState.funds,
                        selected = uiState.selectedFund,
                        onSelect = { viewModel.selectFund(it) }
                    )
                    Spacer(Modifier.height(8.dp))
                }

                if (uiState.wallets.isNotEmpty()) {
                    WalletSelector(
                        wallets = uiState.wallets,
                        selected = uiState.selectedWallet,
                        label = if (uiState.selectedType == TransactionType.EXPENSE) "Ví thanh toán" else "Vào ví",
                        onSelect = { viewModel.selectWallet(it) }
                    )
                    Spacer(Modifier.height(8.dp))
                }

                // ── Error ──
                if (uiState.error != null) {
                    Text(
                        uiState.error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(4.dp))
                }

                // ── Numpad ──
                Numpad(
                    onDigit = { viewModel.appendDigit(it) },
                    onDelete = { viewModel.deleteDigit() },
                    onSave = { viewModel.saveTransaction() },
                    canSave = uiState.canSave && !uiState.isSaving
                )

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ─────────────────────────────────────────
//  Transaction Type Selector
// ─────────────────────────────────────────
@Composable
private fun TransactionTypeSelector(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit
) {
    val types = listOf(
        TransactionType.EXPENSE to "Chi tiêu",
        TransactionType.INCOME to "Thu nhập",
        TransactionType.TRANSFER to "Chuyển tiền"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        types.forEach { (type, label) ->
            val isSelected = selected == type
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) when (type) {
                            TransactionType.EXPENSE -> MaterialTheme.colorScheme.errorContainer
                            TransactionType.INCOME -> MaterialTheme.colorScheme.primaryContainer
                            TransactionType.TRANSFER -> MaterialTheme.colorScheme.tertiaryContainer
                        } else Color.Transparent
                    )
                    .clickable { onSelect(type) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                        !isSelected -> MaterialTheme.colorScheme.onSurfaceVariant
                        type == TransactionType.EXPENSE -> MaterialTheme.colorScheme.onErrorContainer
                        type == TransactionType.INCOME -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
            }
        }
    }
}

// ─────────────────────────────────────────
//  Amount Display
// ─────────────────────────────────────────
@Composable
private fun AmountDisplay(amountText: String, type: TransactionType) {
    val formatter = remember { NumberFormat.getNumberInstance(Locale("vi", "VN")) }
    val amount = amountText.toLongOrNull() ?: 0L
    val displayText = if (amount == 0L) "0" else formatter.format(amount)
    val sign = when (type) {
        TransactionType.EXPENSE -> "-"
        TransactionType.INCOME -> "+"
        TransactionType.TRANSFER -> "⇄ "
    }
    val color = when (type) {
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
        TransactionType.INCOME -> MaterialTheme.colorScheme.primary
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.tertiary
    }
    Text(
        text = "$sign$displayText ₫",
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
        color = color,
        maxLines = 1,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.End
    )
}

// ─────────────────────────────────────────
//  Suggestion Banner
// ─────────────────────────────────────────
@Composable
private fun SuggestionBanner(
    category: Category,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(category.icon, fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Gợi ý: ${category.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Row {
                TextButton(onClick = onDismiss, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("Bỏ", color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f))
                }
                FilledTonalButton(
                    onClick = onAccept,
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text("Chọn")
                }
            }
        }
    }
}

// ─────────────────────────────────────────
//  Category Grid
// ─────────────────────────────────────────
@Composable
private fun CategoryGrid(
    categories: List<Category>,
    selected: Category?,
    onSelect: (Category) -> Unit
) {
    if (categories.isEmpty()) return
    Text(
        "Danh mục",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(6.dp))
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier.heightIn(max = 200.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it.id }) { cat ->
            CategoryChip(
                category = cat,
                isSelected = cat.id == selected?.id,
                onSelect = { onSelect(cat) }
            )
        }
    }
}

@Composable
private fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable { onSelect() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(category.icon, fontSize = 20.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(2.dp))
        Text(
            category.name,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ─────────────────────────────────────────
//  Fund Selector
// ─────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FundSelector(
    funds: List<BudgetFund>,
    selected: BudgetFund?,
    onSelect: (BudgetFund) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selected?.let { "${it.icon} ${it.name}" } ?: "Chọn quỹ",
            onValueChange = {},
            readOnly = true,
            label = { Text("Quỹ ngân sách") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            funds.forEach { fund ->
                DropdownMenuItem(
                    text = { Text("${fund.icon} ${fund.name}") },
                    onClick = { onSelect(fund); expanded = false }
                )
            }
        }
    }
}

// ─────────────────────────────────────────
//  Wallet Selector
// ─────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WalletSelector(
    wallets: List<Wallet>,
    selected: Wallet?,
    label: String,
    onSelect: (Wallet) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selected?.let { "${it.icon} ${it.name}" } ?: "Chọn ví",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            wallets.forEach { wallet ->
                DropdownMenuItem(
                    text = { Text("${wallet.icon} ${wallet.name}") },
                    onClick = { onSelect(wallet); expanded = false }
                )
            }
        }
    }
}

// ─────────────────────────────────────────
//  Custom Numpad
// ─────────────────────────────────────────
@Composable
private fun Numpad(
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onSave: () -> Unit,
    canSave: Boolean
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("000", "0", "⌫")
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { key ->
                    if (key == "⌫") {
                        // Delete key
                        OutlinedButton(
                            onClick = onDelete,
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(key, style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        FilledTonalButton(
                            onClick = { onDigit(key) },
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(key, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Save button
        Button(
            onClick = onSave,
            enabled = canSave,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                "✓  Lưu giao dịch",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
