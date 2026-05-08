package com.dttrn.moneyflow.presentation.screen.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dttrn.moneyflow.presentation.component.MoneyText
import com.dttrn.moneyflow.presentation.screen.addtransaction.AddTransactionSheet
import com.dttrn.moneyflow.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToFunds: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddTransaction by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // ─── Hero header ───
                HomeHeroCard(
                    monthLabel = uiState.currentMonth,
                    spendableAmount = uiState.spendableAmount,
                    todaySpent = uiState.todaySpent,
                    weekSpent = uiState.weekSpent,
                    onSettingsClick = onNavigateToSettings
                )

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(4.dp))

                    // ─── Fund progress section ───
                    if (uiState.funds.isNotEmpty()) {
                        FundProgressSection(
                            funds = uiState.funds,
                            onViewAll = onNavigateToFunds
                        )
                    }

                    // ─── Upcoming payments ───
                    if (uiState.upcomingPayments.isNotEmpty()) {
                        UpcomingPaymentsSection(uiState.upcomingPayments)
                    }

                    // Bottom spacing for FAB
                    Spacer(Modifier.height(80.dp))
                }
            }
        }

        // FAB
        ExtendedFloatingActionButton(
            onClick = { showAddTransaction = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Default.Add, contentDescription = "Thêm") },
            text = { Text("Ghi giao dịch") }
        )
    }

    // Add transaction bottom sheet
    if (showAddTransaction) {
        AddTransactionSheet(
            onDismiss = {
                showAddTransaction = false
                viewModel.refresh()
            }
        )
    }
}

// ─────────────────────────────────────────
//  Hero Card
// ─────────────────────────────────────────
@Composable
private fun HomeHeroCard(
    monthLabel: String,
    spendableAmount: Long,
    todaySpent: Long,
    weekSpent: Long,
    onSettingsClick: () -> Unit
) {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(gradientBrush)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column {
            // Month + settings row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                )
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Spendable amount
            Text(
                text = "💰 Còn lại để tiêu",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
            )
            Spacer(Modifier.height(6.dp))

            // Animated spendable amount
            AnimatedSpendableAmount(amount = spendableAmount)

            Spacer(Modifier.height(4.dp))
            Text(
                text = "sau khi trừ tất cả cam kết",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
            )

            Spacer(Modifier.height(20.dp))

            // Today / Week mini stats
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                SpendMiniStat(label = "Hôm nay", amount = todaySpent)
                SpendMiniStat(label = "Tuần này", amount = weekSpent)
            }
        }
    }
}

@Composable
private fun AnimatedSpendableAmount(amount: Long) {
    val animatedAmount by animateFloatAsState(
        targetValue = amount.toFloat(),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "spendable_anim"
    )
    MoneyText(
        amount = animatedAmount.toLong(),
        style = MaterialTheme.typography.displaySmall,
        color = if (amount >= 0) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.errorContainer
    )
}

@Composable
private fun SpendMiniStat(label: String, amount: Long) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f)
        )
        MoneyText(
            amount = amount,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            showSign = false
        )
    }
}

// ─────────────────────────────────────────
//  Fund Progress Section
// ─────────────────────────────────────────
@Composable
private fun FundProgressSection(
    funds: List<FundProgress>,
    onViewAll: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Quỹ ngân sách",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(onClick = onViewAll) { Text("Xem tất cả") }
        }

        Spacer(Modifier.height(8.dp))

        // Show top 3 funds sorted by highest usage
        funds.take(3).forEach { fp ->
            FundProgressRow(fp = fp)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun FundProgressRow(fp: FundProgress) {
    val statusColor = when (fp.statusColor) {
        FundStatusColor.GREEN -> FundOk
        FundStatusColor.YELLOW -> FundWarning
        FundStatusColor.RED -> FundDanger
        FundStatusColor.EXCEEDED -> FundExceeded
    }

    // Shake animation for exceeded funds
    val shakeAnim = rememberInfiniteTransition(label = "shake_${fp.fund.id}")
    val shakeOffset by shakeAnim.animateFloat(
        initialValue = -2f, targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(80, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shakeOffset"
    )
    val xOffset = if (fp.statusColor == FundStatusColor.EXCEEDED) shakeOffset.dp else 0.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = xOffset),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(fp.fund.icon, fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        fp.fund.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${(fp.progressRatio * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

            // Animated progress bar
            val animatedProgress by animateFloatAsState(
                targetValue = fp.progressRatio.coerceAtMost(1f),
                animationSpec = tween(600, easing = FastOutSlowInEasing),
                label = "progress_${fp.fund.id}"
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )

            Spacer(Modifier.height(6.dp))

            // Spent / Allocated
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Đã dùng: ${formatMoney(fp.fund.spentAmount)} ₫",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val remaining = fp.fund.allocatedAmount - fp.fund.spentAmount
                Text(
                    text = if (remaining >= 0) "Còn: ${formatMoney(remaining)} ₫"
                    else "Vượt: ${formatMoney(-remaining)} ₫",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (remaining >= 0) MaterialTheme.colorScheme.onSurfaceVariant else FundExceeded
                )
            }
        }
    }
}

// ─────────────────────────────────────────
//  Upcoming Payments
// ─────────────────────────────────────────
@Composable
private fun UpcomingPaymentsSection(payments: List<UpcomingPayment>) {
    Column {
        Text(
            "📅 Chi cố định sắp tới",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(4.dp)) {
                payments.take(5).forEachIndexed { index, payment ->
                    UpcomingPaymentRow(payment = payment)
                    if (index < payments.size - 1 && index < 4) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingPaymentRow(payment: UpcomingPayment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Days until indicator
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (payment.daysUntilDue <= 2) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (payment.daysUntilDue == 0) "HN" else "${payment.daysUntilDue}d",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (payment.daysUntilDue <= 2) MaterialTheme.colorScheme.onErrorContainer
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    payment.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    "Ngày ${payment.paymentDay} hàng tháng",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        MoneyText(
            amount = payment.amount,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

private fun formatMoney(amount: Long): String =
    java.text.NumberFormat.getNumberInstance(java.util.Locale("vi", "VN")).format(amount)
