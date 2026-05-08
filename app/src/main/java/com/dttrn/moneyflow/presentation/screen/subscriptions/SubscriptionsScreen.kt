package com.dttrn.moneyflow.presentation.screen.subscriptions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dttrn.moneyflow.domain.model.BillingCycle
import com.dttrn.moneyflow.domain.model.Subscription
import com.dttrn.moneyflow.presentation.component.AmountInputField
import com.dttrn.moneyflow.presentation.component.MoneyText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionsScreen(
    onBack: () -> Unit,
    viewModel: SubscriptionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subscription Tracker 🔔", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddDialog() }) {
                Icon(Icons.Default.Add, contentDescription = "Thêm subscription")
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ── Summary header ──
                item { SubscriptionSummaryCard(uiState) }

                // ── Urgent banner ──
                if (uiState.upcomingCount > 0) {
                    item { UpcomingUrgentBanner(count = uiState.upcomingCount) }
                }

                // ── Subscription list ──
                if (uiState.subscriptions.isEmpty()) {
                    item { EmptySubscriptions() }
                } else {
                    items(uiState.subscriptions, key = { it.subscription.id }) { item ->
                        SubscriptionCard(
                            item = item,
                            onDelete = { viewModel.deleteSubscription(item.subscription.id) }
                        )
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    // Add dialog
    if (uiState.showAddDialog) {
        AddSubscriptionDialog(
            state = formState,
            onNameChange = { viewModel.updateName(it) },
            onIconChange = { viewModel.updateIcon(it) },
            onAmountChange = { viewModel.updateAmount(it) },
            onCycleChange = { viewModel.updateCycle(it) },
            onSave = { viewModel.saveSubscription() },
            onDismiss = { viewModel.hideAddDialog() }
        )
    }
}

@Composable
private fun SubscriptionSummaryCard(state: SubscriptionsUiState) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Tháng / tháng", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                MoneyText(
                    amount = state.totalMonthly,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            VerticalDivider(modifier = Modifier.height(48.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Năm / năm", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                MoneyText(
                    amount = state.totalYearly,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun UpcomingUrgentBanner(count: Int) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Notifications, contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(10.dp))
            Text(
                "$count subscription sắp gia hạn trong 3 ngày tới!",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun SubscriptionCard(
    item: SubscriptionUiItem,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val sub = item.subscription
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (item.isUrgent) 4.dp else 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isUrgent)
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(sub.icon, fontSize = 28.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(sub.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Gia hạn: ${dateFormatter.format(Date(sub.nextBilling))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.isUrgent) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                MoneyText(
                    amount = sub.amount,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    billingCycleLabel(sub.billingCycle),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                // Days countdown badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (item.isUrgent) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        if (item.daysUntilRenewal == 0L) "Hôm nay!" else "${item.daysUntilRenewal}d",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isUrgent) MaterialTheme.colorScheme.onError
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Xóa",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hủy subscription?") },
            text = { Text("\"${sub.name}\" sẽ bị xóa khỏi danh sách theo dõi.") },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Xóa") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun AddSubscriptionDialog(
    state: AddSubscriptionFormState,
    onNameChange: (String) -> Unit,
    onIconChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCycleChange: (BillingCycle) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val icons = listOf("📱", "🎬", "🎵", "🤖", "📰", "☁️", "🎮", "📺", "🏋️", "💊")
    val cycles = listOf(
        BillingCycle.WEEKLY to "Hàng tuần",
        BillingCycle.MONTHLY to "Hàng tháng",
        BillingCycle.YEARLY to "Hàng năm"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm Subscription mới") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(icons.size) { i ->
                        FilterChip(
                            selected = state.icon == icons[i],
                            onClick = { onIconChange(icons[i]) },
                            label = { Text(icons[i], fontSize = 20.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text("Tên dịch vụ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                AmountInputField(
                    value = state.amount,
                    onValueChange = onAmountChange,
                    label = "Số tiền"
                )
                // Billing cycle chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    cycles.forEach { (cycle, label) ->
                        FilterChip(
                            selected = state.billingCycle == cycle,
                            onClick = { onCycleChange(cycle) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = state.isValid) { Text("Thêm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

@Composable
private fun EmptySubscriptions() {
    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔔", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(16.dp))
            Text("Chưa có subscription nào", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("Thêm để theo dõi Netflix, Spotify...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
        }
    }
}

private fun billingCycleLabel(cycle: BillingCycle) = when (cycle) {
    BillingCycle.WEEKLY -> "/tuần"
    BillingCycle.MONTHLY -> "/tháng"
    BillingCycle.YEARLY -> "/năm"
}
