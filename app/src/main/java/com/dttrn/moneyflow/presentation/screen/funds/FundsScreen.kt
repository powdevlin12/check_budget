package com.dttrn.moneyflow.presentation.screen.funds

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dttrn.moneyflow.presentation.component.MoneyText
import com.dttrn.moneyflow.presentation.screen.home.FundProgress
import com.dttrn.moneyflow.presentation.screen.home.FundStatusColor
import com.dttrn.moneyflow.presentation.theme.*

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FundsScreen(
    onFundClick: (Long) -> Unit,
    viewModel: FundsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteConfirm by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Quỹ ngân sách",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "Quản lý & theo dõi chi tiêu",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Add fund */ },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 120.dp)

            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm quỹ")
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.funds.isEmpty()) {
            EmptyFundsPlaceholder(Modifier.fillMaxSize().padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary header
                item {
                    FundsSummaryHeader(
                        totalAllocated = uiState.totalAllocated,
                        totalSpent = uiState.totalSpent,
                        totalRemaining = uiState.totalRemaining
                    )
                }

                item {
                    Text(
                        "Danh sách quỹ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }

                items(
                    items = uiState.funds,
                    key = { it.fund.id }
                ) { fp ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart && fp.fund.isCustom) {
                                showDeleteConfirm = fp.fund.id
                            }
                            false // don't auto-dismiss
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        modifier = Modifier.animateItem(),
                        enableDismissFromStartToEnd = false,
                        enableDismissFromEndToStart = fp.fund.isCustom,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(end = 24.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Xóa",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    ) {
                        FundCard(
                            fp = fp,
                            onClick = { onFundClick(fp.fund.id) }
                        )
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    // Delete confirmation dialog
    showDeleteConfirm?.let { fundId ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Xóa quỹ?", fontWeight = FontWeight.Bold) },
            text = { Text("Quỹ này sẽ bị xóa vĩnh viễn. Giao dịch liên quan vẫn còn.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFund(fundId)
                        showDeleteConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Xóa", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) { Text("Hủy") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun FundsSummaryHeader(
    totalAllocated: Long,
    totalSpent: Long,
    totalRemaining: Long
) {
    val isOverBudget = totalRemaining < 0
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = if (isOverBudget) listOf(
                        MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                    ) else listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                "Tổng quan tháng này",
                style = MaterialTheme.typography.labelMedium,
                color = if (isOverBudget) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val textColor = if (isOverBudget) MaterialTheme.colorScheme.onErrorContainer
                else MaterialTheme.colorScheme.onPrimary
                SummaryColumn("Phân bổ", totalAllocated, textColor.copy(alpha = 0.85f), textColor)
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(44.dp)
                        .background(textColor.copy(alpha = 0.25f))
                        .align(Alignment.CenterVertically)
                )
                SummaryColumn("Đã dùng", totalSpent, textColor.copy(alpha = 0.85f), textColor.copy(alpha = 0.9f))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(44.dp)
                        .background(textColor.copy(alpha = 0.25f))
                        .align(Alignment.CenterVertically)
                )
                SummaryColumn(
                    label = if (isOverBudget) "Vượt" else "Còn lại",
                    amount = if (isOverBudget) -totalRemaining else totalRemaining,
                    labelColor = textColor.copy(alpha = 0.85f),
                    valueColor = textColor
                )
            }
        }
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    amount: Long,
    labelColor: androidx.compose.ui.graphics.Color,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(4.dp))
        MoneyText(amount = amount, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}

@Composable
private fun FundCard(fp: FundProgress, onClick: () -> Unit) {
    val statusColor = when (fp.statusColor) {
        FundStatusColor.GREEN -> FundOk
        FundStatusColor.YELLOW -> FundWarning
        FundStatusColor.RED -> FundDanger
        FundStatusColor.EXCEEDED -> FundExceeded
    }

    val shakeAnim = rememberInfiniteTransition(label = "shake_fund_${fp.fund.id}")
    val shakeOffset by shakeAnim.animateFloat(
        initialValue = -2f, targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(80, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake"
    )
    val xOffset = if (fp.statusColor == FundStatusColor.EXCEEDED) shakeOffset.dp else 0.dp

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().offset(x = xOffset),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Status color top accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(statusColor.copy(alpha = 0.7f), statusColor)
                        )
                    )
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(statusColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(fp.fund.icon, fontSize = 22.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                fp.fund.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${fp.fund.percentage.toInt()}% ngân sách tháng",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = statusColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            "${(fp.progressRatio * 100).toInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Progress bar
                val animatedProgress by animateFloatAsState(
                    targetValue = fp.progressRatio.coerceAtMost(1f),
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "fund_progress"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(statusColor.copy(alpha = 0.6f), statusColor)
                                )
                            )
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Chi: ${formatMoney(fp.fund.spentAmount)} ₫",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "/ ${formatMoney(fp.fund.allocatedAmount)} ₫",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val remaining = fp.fund.allocatedAmount - fp.fund.spentAmount
                if (remaining < 0) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FundExceeded.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "⚠️ Vượt: ${formatMoney(-remaining)} ₫",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = FundExceeded,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Còn lại: ${formatMoney(remaining)} ₫",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFundsPlaceholder(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("💰", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(16.dp))
            Text(
                "Chưa có quỹ nào",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Nhấn + để tạo quỹ đầu tiên",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatMoney(amount: Long): String =
    java.text.NumberFormat.getNumberInstance(java.util.Locale("vi", "VN")).format(amount)
