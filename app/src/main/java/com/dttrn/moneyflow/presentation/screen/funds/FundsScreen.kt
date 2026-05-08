package com.dttrn.moneyflow.presentation.screen.funds

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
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
            TopAppBar(title = { Text("Quỹ ngân sách 💰", fontWeight = FontWeight.Bold) })
        },
        floatingActionButton = {
            // TODO Sprint 4: Add custom fund dialog
            FloatingActionButton(onClick = { /* Add fund */ }) {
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
                                    .clip(RoundedCornerShape(14.dp))
                                    .padding(end = 16.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Xóa",
                                    tint = MaterialTheme.colorScheme.error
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
            title = { Text("Xóa quỹ?") },
            text = { Text("Quỹ này sẽ bị xóa vĩnh viễn. Giao dịch liên quan vẫn còn.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFund(fundId)
                        showDeleteConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Xóa") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun FundsSummaryHeader(
    totalAllocated: Long,
    totalSpent: Long,
    totalRemaining: Long
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SummaryColumn("Phân bổ", totalAllocated, MaterialTheme.colorScheme.onPrimaryContainer)
            VerticalDivider(Modifier.height(40.dp))
            SummaryColumn("Đã dùng", totalSpent, MaterialTheme.colorScheme.error)
            VerticalDivider(Modifier.height(40.dp))
            SummaryColumn(
                "Còn lại", totalRemaining,
                if (totalRemaining >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun SummaryColumn(label: String, amount: Long, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(4.dp))
        MoneyText(amount = amount, style = MaterialTheme.typography.titleSmall, color = color)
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(fp.fund.icon, fontSize = 24.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            fp.fund.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${fp.fund.percentage.toInt()}% ngân sách",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    "${(fp.progressRatio * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            Spacer(Modifier.height(12.dp))

            // Progress bar
            val animatedProgress by animateFloatAsState(
                targetValue = fp.progressRatio.coerceAtMost(1f),
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "fund_progress"
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Đã dùng: ${formatMoney(fp.fund.spentAmount)} ₫",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "/ ${formatMoney(fp.fund.allocatedAmount)} ₫",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val remaining = fp.fund.allocatedAmount - fp.fund.spentAmount
            Text(
                text = if (remaining >= 0) "Còn lại: ${formatMoney(remaining)} ₫"
                else "⚠️ Vượt: ${formatMoney(-remaining)} ₫",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (remaining >= 0) MaterialTheme.colorScheme.primary else FundExceeded,
                modifier = Modifier.padding(top = 2.dp)
            )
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
