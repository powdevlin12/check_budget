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
import androidx.compose.ui.draw.shadow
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
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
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
                    Spacer(Modifier.height(96.dp))
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = { showAddTransaction = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 120.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Text("Ghi giao dịch", fontWeight = FontWeight.SemiBold)
            }
        }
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
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val gradientBrush = Brush.linearGradient(
        colors = if (isDark) listOf(
            Color(0xFF004F4F),
            Color(0xFF002E4A),
            Color(0xFF001A33)
        ) else listOf(
            Color(0xFF006A6A),
            Color(0xFF00547A),
            Color(0xFF004060)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(gradientBrush)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Column {
            // Month + settings row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tổng quan",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.6f),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable(onClick = onSettingsClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Spendable amount
            Text(
                text = "💰 Còn lại để tiêu",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 0.5.sp
            )
            Spacer(Modifier.height(8.dp))

            // Animated spendable amount
            AnimatedSpendableAmount(amount = spendableAmount)

            Spacer(Modifier.height(4.dp))
            Text(
                text = "sau khi trừ tất cả cam kết",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.5f)
            )

            Spacer(Modifier.height(28.dp))

            // Today / Week mini stats in glass chips
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SpendMiniStat(label = "Hôm nay", amount = todaySpent, modifier = Modifier.weight(1f))
                SpendMiniStat(label = "Tuần này", amount = weekSpent, modifier = Modifier.weight(1f))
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
        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
        color = if (amount >= 0) Color.White else Color(0xFFFFB4AB)
    )
}

@Composable
private fun SpendMiniStat(label: String, amount: Long, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f)
            )
            Spacer(Modifier.height(4.dp))
            MoneyText(
                amount = amount,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                showSign = false
            )
        }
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
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = onViewAll,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    "Xem tất cả →",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Show top 3 funds sorted by highest usage
            funds.take(3).forEach { fp ->
                FundProgressRow(fp = fp)
            }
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

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = xOffset),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(statusColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(fp.fund.icon, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            fp.fund.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${fp.fund.percentage.toInt()}% thu nhập",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "${(fp.progressRatio * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Animated progress bar
            val animatedProgress by animateFloatAsState(
                targetValue = fp.progressRatio.coerceAtMost(1f),
                animationSpec = tween(600, easing = FastOutSlowInEasing),
                label = "progress_${fp.fund.id}"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(statusColor.copy(alpha = 0.7f), statusColor)
                            )
                        )
                )
            }

            Spacer(Modifier.height(8.dp))

            // Spent / Remaining
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Chi: ${formatMoney(fp.fund.spentAmount)} ₫",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val remaining = fp.fund.allocatedAmount - fp.fund.spentAmount
                Text(
                    text = if (remaining >= 0) "Còn: ${formatMoney(remaining)} ₫"
                    else "Vượt: ${formatMoney(-remaining)} ₫",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (remaining >= 0) MaterialTheme.colorScheme.onSurfaceVariant else FundExceeded,
                    fontWeight = if (remaining < 0) FontWeight.SemiBold else FontWeight.Normal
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
            "Chi cố định sắp tới",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                payments.take(5).forEachIndexed { index, payment ->
                    UpcomingPaymentRow(payment = payment)
                    if (index < payments.size - 1 && index < 4) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingPaymentRow(payment: UpcomingPayment) {
    val isUrgent = payment.daysUntilDue <= 2
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // Days until indicator
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isUrgent) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (payment.daysUntilDue == 0) "HN" else "${payment.daysUntilDue}d",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isUrgent) MaterialTheme.colorScheme.onErrorContainer
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    payment.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.error
        )
    }
}

private fun formatMoney(amount: Long): String =
    java.text.NumberFormat.getNumberInstance(java.util.Locale("vi", "VN")).format(amount)
