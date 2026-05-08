package com.dttrn.moneyflow.presentation.screen.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dttrn.moneyflow.presentation.component.AmountInputField
import com.dttrn.moneyflow.presentation.component.SummaryCard

private val suggestedExpenses = listOf(
    "Tiền nhà" to "🏠",
    "Điện nước" to "💡",
    "Internet" to "🌐",
    "Trả góp" to "💳",
    "Tiền ăn" to "🍜",
    "Bảo hiểm" to "🛡️",
    "Học phí" to "📚",
)

@Composable
fun OnboardingFixedExpenseStep(
    uiState: OnboardingUiState,
    onAddExpense: (name: String, paymentDay: Int) -> Unit,
    onAddSuggested: (name: String) -> Unit,
    onUpdateExpense: (id: String, name: String?, amount: String?, paymentDay: Int?) -> Unit,
    onRemoveExpense: (id: String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Filter out already-added suggestions
    val addedNames = uiState.fixedExpenses.map { it.name }

    Column(modifier = modifier) {
        // Header
        Text(
            text = "Chi phí cố định 📅",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Các khoản phải trả mỗi tháng sẽ được trừ tự động khỏi ngân sách",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        // Suggestion chips
        Text(
            text = "Gợi ý nhanh:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(suggestedExpenses) { (name, icon) ->
                val alreadyAdded = addedNames.contains(name)
                FilterChip(
                    selected = alreadyAdded,
                    onClick = { if (!alreadyAdded) onAddSuggested(name) },
                    label = { Text("$icon $name") }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Fixed expense list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.fixedExpenses.isEmpty()) {
                item {
                    EmptyExpenseHint(onAddExpense = { onAddExpense("", 1) })
                }
            }

            items(uiState.fixedExpenses, key = { it.id }) { entry ->
                FixedExpenseEntryCard(
                    entry = entry,
                    onNameChange = { onUpdateExpense(entry.id, it, null, null) },
                    onAmountChange = { onUpdateExpense(entry.id, null, it, null) },
                    onPaymentDayChange = { onUpdateExpense(entry.id, null, null, it) },
                    onDelete = { onRemoveExpense(entry.id) }
                )
            }

            item {
                OutlinedButton(
                    onClick = { onAddExpense("", 1) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Thêm khoản chi cố định")
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }

        // Warning banner
        if (uiState.fixedExpenseWarning != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.fixedExpenseWarning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        // Summary row: income | fixed | available
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryCard(
                title = "Thu nhập",
                amount = uiState.totalIncome,
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            SummaryCard(
                title = "Chi cố định",
                amount = uiState.totalFixedExpenses,
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        }

        Spacer(Modifier.height(8.dp))

        SummaryCard(
            title = "💡 Còn lại để chia quỹ",
            amount = uiState.availableAmount.coerceAtLeast(0L),
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )

        Spacer(Modifier.height(16.dp))

        // Navigation buttons
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Quay lại")
            }
            Button(
                onClick = onNext,
                modifier = Modifier.weight(2f).height(52.dp),
                enabled = uiState.isStep2Valid,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Tiếp theo →", style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun EmptyExpenseHint(onAddExpense: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🎉", style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Không có chi phí cố định!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Hoặc nhấn gợi ý ở trên để thêm nhanh",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FixedExpenseEntryCard(
    entry: FixedExpenseEntry,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onPaymentDayChange: (Int) -> Unit,
    onDelete: () -> Unit
) {
    var showDayPicker by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = entry.name,
                    onValueChange = onNameChange,
                    label = { Text("Tên khoản chi") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Xóa",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AmountInputField(
                    value = entry.amount,
                    onValueChange = onAmountChange,
                    label = "Số tiền",
                    modifier = Modifier.weight(1f)
                )

                // Payment day button
                OutlinedButton(
                    onClick = { showDayPicker = true },
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Ngày",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${entry.paymentDay}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Payment day picker dialog
    if (showDayPicker) {
        PaymentDayPickerDialog(
            currentDay = entry.paymentDay,
            onDaySelected = {
                onPaymentDayChange(it)
                showDayPicker = false
            },
            onDismiss = { showDayPicker = false }
        )
    }
}

@Composable
private fun PaymentDayPickerDialog(
    currentDay: Int,
    onDaySelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn ngày thanh toán") },
        text = {
            // 4 columns x 8 rows of days 1-31
            Column {
                (1..31).chunked(7).forEach { rowDays ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowDays.forEach { day ->
                            FilterChip(
                                selected = day == currentDay,
                                onClick = { onDaySelected(day) },
                                label = {
                                    Text(
                                        text = day.toString(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Xong") }
        }
    )
}
