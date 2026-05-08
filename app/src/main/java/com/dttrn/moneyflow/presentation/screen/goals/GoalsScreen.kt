package com.dttrn.moneyflow.presentation.screen.goals

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dttrn.moneyflow.domain.model.FinancialGoal
import com.dttrn.moneyflow.presentation.component.AmountInputField
import com.dttrn.moneyflow.presentation.component.MoneyText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    onGoalClick: (Long) -> Unit,
    viewModel: GoalsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val addGoalState by viewModel.addGoalState.collectAsStateWithLifecycle()
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mục tiêu tài chính", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Theo dõi mục tiêu tiết kiệm", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 120.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm mục tiêu")
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.activeGoals.isEmpty() && uiState.completedGoals.isEmpty()) {
                    item { GoalEmptyState() }
                }

                // Active goals
                if (uiState.activeGoals.isNotEmpty()) {
                    item {
                        Text(
                            "Đang thực hiện",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    items(uiState.activeGoals, key = { it.goal.id }) { gp ->
                        GoalCard(
                            goalProgress = gp,
                            onClick = { onGoalClick(gp.goal.id) },
                            onContribute = { viewModel.contribute(gp.goal.id, it) },
                            onDelete = { viewModel.deleteGoal(gp.goal.id) }
                        )
                    }
                }

                // Completed goals
                if (uiState.completedGoals.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Đã hoàn thành ✅",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    items(uiState.completedGoals, key = { it.id }) { goal ->
                        CompletedGoalCard(goal = goal)
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    // Add Goal Dialog
    if (uiState.showAddDialog) {
        AddGoalDialog(
            state = addGoalState,
            wallets = wallets,
            onNameChange = { viewModel.updateAddGoalName(it) },
            onIconChange = { viewModel.updateAddGoalIcon(it) },
            onTargetChange = { viewModel.updateAddGoalTarget(it) },
            onCurrentChange = { viewModel.updateAddGoalCurrent(it) },
            onWalletChange = { viewModel.updateAddGoalWallet(it) },
            onSave = { viewModel.saveGoal() },
            onDismiss = { viewModel.hideAddDialog() }
        )
    }
}

// ─────────────────────────────────────────
//  Goal Card
// ─────────────────────────────────────────
@Composable
private fun GoalCard(
    goalProgress: GoalProgress,
    onClick: () -> Unit,
    onContribute: (Long) -> Unit,
    onDelete: () -> Unit
) {
    var showContributeDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val goal = goalProgress.goal
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        // Accent top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = when {
                            goalProgress.progressRatio >= 1f -> listOf(Color(0xFF2E7D32), Color(0xFF43A047))
                            goalProgress.daysLeft < 30 -> listOf(Color(0xFFC62828), Color(0xFFEF5350))
                            else -> listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), MaterialTheme.colorScheme.primary)
                        }
                    )
                )
        )
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(goal.icon, fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(goal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (goal.deadline != null) "⏰ ${dateFormatter.format(Date(goal.deadline))}" else "Không giới hạn",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (goalProgress.daysLeft < 30) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), modifier = Modifier.size(16.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            // Amount progress text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MoneyText(goal.currentAmount, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                MoneyText(goal.targetAmount, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(8.dp))

            // Progress bar
            val animatedProgress by animateFloatAsState(
                targetValue = goalProgress.progressRatio.coerceAtMost(1f),
                animationSpec = tween(800, easing = FastOutSlowInEasing),
                label = "goal_progress_${goal.id}"
            )
            val barColor = when {
                goalProgress.progressRatio >= 1f -> Color(0xFF2E7D32)
                goalProgress.daysLeft < 30 -> MaterialTheme.colorScheme.error
                goalProgress.progressRatio > 0.7f -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.primary
            }
            Box(
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(animatedProgress).height(10.dp).clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(listOf(barColor.copy(alpha = 0.7f), barColor)))
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                "${(goalProgress.progressRatio * 100).toInt()}% hoàn thành",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))

            // Monthly saving hint
            if (goalProgress.monthsLeft > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💡", fontSize = 14.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Cần tiết kiệm ${formatMoney(goalProgress.monthlySaving)} ₫/tháng trong ${goalProgress.monthsLeft} tháng",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Contribute button
            Button(
                onClick = { showContributeDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nạp tiền vào mục tiêu", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showContributeDialog) {
        ContributeDialog(
            goalName = goal.name,
            onContribute = { amount ->
                onContribute(amount)
                showContributeDialog = false
            },
            onDismiss = { showContributeDialog = false }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Xóa mục tiêu?", fontWeight = FontWeight.Bold) },
            text = { Text("Mục tiêu \"${goal.name}\" sẽ bị xóa.") },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Xóa", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Hủy") } },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

// ─────────────────────────────────────────
//  Completed Goal Card
// ─────────────────────────────────────────
@Composable
private fun CompletedGoalCard(goal: FinancialGoal) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(goal.icon, fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(goal.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    MoneyText(goal.targetAmount, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF2E7D32).copy(alpha = 0.15f)) {
                Text("✅ Hoàn thành", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
    }
}

// ─────────────────────────────────────────
//  Contribute Dialog
// ─────────────────────────────────────────
@Composable
private fun ContributeDialog(
    goalName: String,
    onContribute: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nạp tiền vào \"$goalName\"", fontWeight = FontWeight.Bold) },
        text = {
            AmountInputField(
                value = amountText,
                onValueChange = { amountText = it },
                label = "Số tiền nạp"
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    if (amount > 0L) onContribute(amount)
                },
                enabled = (amountText.toLongOrNull() ?: 0L) > 0L,
                shape = RoundedCornerShape(12.dp)
            ) { Text("Nạp", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
        shape = RoundedCornerShape(24.dp)
    )
}

// ─────────────────────────────────────────
//  Add Goal Dialog
// ─────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGoalDialog(
    state: AddGoalState,
    wallets: List<com.dttrn.moneyflow.domain.model.Wallet>,
    onNameChange: (String) -> Unit,
    onIconChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onCurrentChange: (String) -> Unit,
    onWalletChange: (Long?) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val goalIcons = listOf("🎯", "🏠", "💻", "🚗", "✈️", "📱", "🎓", "💍", "🏖️", "💰")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm mục tiêu mới", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Icon picker
                Column {
                    Text("Chọn biểu tượng", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(goalIcons.size) { i ->
                            FilterChip(
                                selected = state.icon == goalIcons[i],
                                onClick = { onIconChange(goalIcons[i]) },
                                label = { Text(goalIcons[i], fontSize = 20.sp) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text("Tên mục tiêu") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
                AmountInputField(
                    value = state.targetAmount,
                    onValueChange = onTargetChange,
                    label = "Số tiền mục tiêu"
                )
                AmountInputField(
                    value = state.currentAmount,
                    onValueChange = onCurrentChange,
                    label = "Đã tiết kiệm được"
                )
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = state.isValid, shape = RoundedCornerShape(12.dp)) {
                Text("Tạo mục tiêu", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
        shape = RoundedCornerShape(24.dp)
    )
}

// ─────────────────────────────────────────
//  Empty State
// ─────────────────────────────────────────
@Composable
private fun GoalEmptyState() {
    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎯", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(16.dp))
            Text("Chưa có mục tiêu nào", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("Nhấn + để đặt mục tiêu tài chính đầu tiên", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun formatMoney(amount: Long): String =
    NumberFormat.getNumberInstance(Locale("vi", "VN")).format(amount)
