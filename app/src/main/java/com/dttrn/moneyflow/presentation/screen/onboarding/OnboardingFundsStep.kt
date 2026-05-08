package com.dttrn.moneyflow.presentation.screen.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dttrn.moneyflow.presentation.component.MoneyText
import com.dttrn.moneyflow.presentation.component.SummaryCard
import kotlin.math.abs

@Composable
fun OnboardingFundsStep(
    uiState: OnboardingUiState,
    onSelectPreset: (FundPreset) -> Unit,
    onUpdateFund: (id: String, name: String?, percentage: String?, icon: String?) -> Unit,
    onAddCustomFund: () -> Unit,
    onRemoveFund: (id: String) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPct = uiState.totalPercentage
    val pctOk = abs(totalPct - 100.0) < 0.01

    Column(modifier = modifier) {
        // Header
        Text(
            text = "Chia quỹ ngân sách 🗂️",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Phân bổ ${uiState.availableAmount.let { if (it > 0L) formatAmount(it) + " ₫" else "ngân sách" }} vào các quỹ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        // Preset selector
        PresetSelector(
            selected = uiState.selectedPreset,
            onSelect = onSelectPreset
        )

        Spacer(Modifier.height(16.dp))

        // Fund list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(uiState.fundEntries, key = { it.id }) { fund ->
                FundAllocationCard(
                    fund = fund,
                    availableAmount = uiState.availableAmount,
                    canDelete = uiState.selectedPreset == FundPreset.CUSTOM && uiState.fundEntries.size > 1,
                    onNameChange = { onUpdateFund(fund.id, it, null, null) },
                    onPercentageChange = { onUpdateFund(fund.id, null, it, null) },
                    onDelete = { onRemoveFund(fund.id) }
                )
            }

            if (uiState.selectedPreset == FundPreset.CUSTOM) {
                item {
                    OutlinedButton(
                        onClick = onAddCustomFund,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Thêm quỹ")
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }

        // Total % indicator
        PercentageTotalBar(
            totalPercentage = totalPct,
            error = uiState.fundPercentageError
        )

        Spacer(Modifier.height(12.dp))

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
                onClick = onComplete,
                modifier = Modifier.weight(2f).height(52.dp),
                enabled = uiState.isStep3Valid && !uiState.isSaving,
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("🎉 Bắt đầu!", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PresetSelector(
    selected: FundPreset,
    onSelect: (FundPreset) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PresetCard(
            label = "50/30/20",
            emoji = "📊",
            description = "Cổ điển",
            isSelected = selected == FundPreset.RULE_50_30_20,
            onClick = { onSelect(FundPreset.RULE_50_30_20) },
            modifier = Modifier.weight(1f)
        )
        PresetCard(
            label = "Cân bằng",
            emoji = "⚖️",
            description = "5 quỹ",
            isSelected = selected == FundPreset.BALANCED,
            onClick = { onSelect(FundPreset.BALANCED) },
            modifier = Modifier.weight(1f)
        )
        PresetCard(
            label = "Tùy chỉnh",
            emoji = "✏️",
            description = "Tự chia",
            isSelected = selected == FundPreset.CUSTOM,
            onClick = { onSelect(FundPreset.CUSTOM) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PresetCard(
    label: String,
    emoji: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(200),
        label = "presetBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "presetBg"
    )

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(width = if (isSelected) 2.dp else 1.dp, color = borderColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FundAllocationCard(
    fund: FundEntry,
    availableAmount: Long,
    canDelete: Boolean,
    onNameChange: (String) -> Unit,
    onPercentageChange: (String) -> Unit,
    onDelete: () -> Unit
) {
    val allocatedAmount = (availableAmount * fund.percentageDouble / 100.0).toLong()

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Text(text = fund.icon, style = MaterialTheme.typography.headlineSmall)

            Spacer(Modifier.width(12.dp))

            // Name + allocated amount
            Column(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = fund.name,
                    onValueChange = onNameChange,
                    label = { Text("Tên quỹ") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (availableAmount > 0L && fund.percentageDouble > 0.0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "≈ ${formatAmount(allocatedAmount)} ₫/tháng",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            // Percentage input
            OutlinedTextField(
                value = fund.percentage,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() || it == '.' }
                    if (digits.length <= 5) onPercentageChange(digits)
                },
                label = { Text("%") },
                suffix = { Text("%") },
                singleLine = true,
                modifier = Modifier.width(90.dp),
                shape = RoundedCornerShape(10.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            )

            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Xóa quỹ",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun PercentageTotalBar(
    totalPercentage: Double,
    error: String?
) {
    val pctOk = error == null && abs(totalPercentage - 100.0) < 0.01
    val barColor by animateColorAsState(
        targetValue = when {
            pctOk -> MaterialTheme.colorScheme.primary
            totalPercentage > 100.0 -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.tertiary
        },
        animationSpec = tween(300),
        label = "barColor"
    )

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tổng phân bổ:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${totalPercentage.toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }

        Spacer(Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { (totalPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        if (error != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        } else if (pctOk) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "✅ Phân bổ hoàn hảo!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun formatAmount(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale("vi", "VN")).format(amount)
}
