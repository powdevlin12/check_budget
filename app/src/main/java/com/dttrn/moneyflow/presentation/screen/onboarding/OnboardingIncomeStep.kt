package com.dttrn.moneyflow.presentation.screen.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dttrn.moneyflow.domain.model.IncomeType
import com.dttrn.moneyflow.presentation.component.AmountInputField
import com.dttrn.moneyflow.presentation.component.SummaryCard

@Composable
fun OnboardingIncomeStep(
    uiState: OnboardingUiState,
    onAddIncome: () -> Unit,
    onUpdateIncome: (id: String, name: String?, amount: String?, type: IncomeType?) -> Unit,
    onRemoveIncome: (id: String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Header
        Text(
            text = "Thu nhập của bạn 💰",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Nhập thu nhập hàng tháng để tính ngân sách chính xác",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        // Income entries list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.incomeEntries, key = { it.id }) { entry ->
                IncomeEntryCard(
                    entry = entry,
                    canDelete = uiState.incomeEntries.size > 1,
                    onNameChange = { onUpdateIncome(entry.id, it, null, null) },
                    onAmountChange = { onUpdateIncome(entry.id, null, it, null) },
                    onTypeChange = { onUpdateIncome(entry.id, null, null, it) },
                    onDelete = { onRemoveIncome(entry.id) }
                )
            }

            item {
                // Add income button
                OutlinedButton(
                    onClick = onAddIncome,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Thêm nguồn thu nhập")
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }

        // Total income summary
        SummaryCard(
            title = "Tổng thu nhập / tháng",
            amount = uiState.totalIncome,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // Next button
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = uiState.isStep1Valid,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Tiếp theo →", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun IncomeEntryCard(
    entry: IncomeEntry,
    canDelete: Boolean,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onTypeChange: (IncomeType) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Income type chip row
                IncomeTypeSelector(
                    selected = entry.type,
                    onSelect = onTypeChange,
                    modifier = Modifier.weight(1f)
                )
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Xóa",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = entry.name,
                onValueChange = onNameChange,
                label = { Text("Tên nguồn thu") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(10.dp))

            AmountInputField(
                value = entry.amount,
                onValueChange = onAmountChange,
                label = "Số tiền / tháng"
            )
        }
    }
}

@Composable
private fun IncomeTypeSelector(
    selected: IncomeType,
    onSelect: (IncomeType) -> Unit,
    modifier: Modifier = Modifier
) {
    val types = listOf(
        IncomeType.SALARY to "Lương",
        IncomeType.SIDE_JOB to "Phụ",
        IncomeType.BONUS to "Thưởng",
        IncomeType.OTHER to "Khác"
    )
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        types.forEach { (type, label) ->
            FilterChip(
                selected = selected == type,
                onClick = { onSelect(type) },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}
